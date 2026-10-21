#!/usr/bin/env python3
"""Isolated PTY driver for the order-domain CLI.

One VERIFY_RUN_ID is one JVM. The daemon holds the PTY; send/doctor/cleanup
attach to that run's state dir and never signal a process by name.
"""

import argparse
import os
import pty
import select
import shutil
import signal
import socket
import subprocess
import sys
import time
from pathlib import Path

BANNER = "=== ORDER DOMAIN CLI v1.0 ==="
HELP_LINE = "Type 'HELP' for available commands."
ALICE = "com.orderdomain.model.Account created: ID 1001 | Holder: Alice | Balance: $0.00"
BOB = "com.orderdomain.model.Account created: ID 1002 | Holder: Bob | Balance: $0.00"


def repo_root():
    return Path(__file__).resolve().parents[4]


def state_dir(run_id):
    return Path("/tmp") / f"order-domain-verify-{run_id}"


def require_run_id(args):
    run_id = args.run_id or os.environ.get("VERIFY_RUN_ID")
    if not run_id:
        sys.exit("Set VERIFY_RUN_ID or pass --run-id. Refusing a shared default.")
    if "/" in run_id or run_id in (".", ".."):
        sys.exit(f"invalid run id: {run_id}")
    return run_id


def java_home():
    env_home = os.environ.get("JAVA_HOME")
    if env_home:
        return env_home
    try:
        return subprocess.check_output(
            ["/usr/libexec/java_home", "-v", "25"], text=True
        ).strip()
    except (OSError, subprocess.CalledProcessError) as exc:
        sys.exit(f"Java 25 not found via JAVA_HOME or /usr/libexec/java_home: {exc}")


def cmdline(pid):
    try:
        return subprocess.check_output(
            ["ps", "-p", str(pid), "-o", "command="], text=True, stderr=subprocess.DEVNULL
        ).strip()
    except subprocess.CalledProcessError:
        return ""


def pid_alive(pid):
    if pid <= 0:
        return False
    try:
        os.kill(pid, 0)
    except OSError:
        return False
    return True


def read_pid(path):
    try:
        return int(path.read_text().strip())
    except (OSError, ValueError):
        return 0


def read_until_idle(fd, proc, idle=0.4, timeout=20):
    buf = b""
    deadline = time.time() + timeout
    last = time.time()
    saw = False
    while time.time() < deadline:
        if proc.poll() is not None:
            while True:
                ready, _, _ = select.select([fd], [], [], 0.05)
                if not ready:
                    break
                try:
                    chunk = os.read(fd, 4096)
                except OSError:
                    chunk = b""
                if not chunk:
                    break
                buf += chunk
            break
        ready, _, _ = select.select([fd], [], [], 0.05)
        if ready:
            try:
                chunk = os.read(fd, 4096)
            except OSError:
                break
            if not chunk:
                break
            buf += chunk
            saw = True
            last = time.time()
        elif saw and (time.time() - last) >= idle:
            break
    return buf.decode("utf-8", errors="replace")


def append_transcript(state, text):
    path = state / "transcript.txt"
    with path.open("a", encoding="utf-8") as handle:
        handle.write(text)


def compile_and_classpath(repo, env):
    compile_proc = subprocess.run(
        ["./mvnw", "-q", "-DskipTests", "compile"],
        cwd=repo,
        env=env,
    )
    if compile_proc.returncode != 0:
        sys.exit(f"compile failed with status {compile_proc.returncode}")
    classpath_file = repo / "target" / "verify-classpath.txt"
    dep = subprocess.run(
        [
            "./mvnw",
            "-q",
            "-DincludeScope=compile",
            "dependency:build-classpath",
            f"-Dmdep.outputFile={classpath_file}",
        ],
        cwd=repo,
        env=env,
    )
    if dep.returncode != 0:
        sys.exit(f"classpath build failed with status {dep.returncode}")
    deps = classpath_file.read_text().strip()
    classes = repo / "target" / "classes"
    return f"{classes}{os.pathsep}{deps}"


def serve(state, master, proc):
    sock_path = state / "control.sock"
    if sock_path.exists():
        sock_path.unlink()
    server = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
    server.bind(str(sock_path))
    os.chmod(sock_path, 0o600)
    server.listen(1)
    server.settimeout(1.0)

    def stop(signum, _frame):
        if proc.poll() is None:
            proc.terminate()
        server.close()
        os._exit(0)

    signal.signal(signal.SIGTERM, stop)
    signal.signal(signal.SIGINT, stop)

    while True:
        try:
            conn, _ = server.accept()
        except socket.timeout:
            if proc.poll() is not None:
                break
            continue
        try:
            header = b""
            while not header.endswith(b"\n") and len(header) < 8192:
                piece = conn.recv(1)
                if not piece:
                    break
                header += piece
            line = header.decode("utf-8", errors="replace").rstrip("\n")
            if line == "PING":
                payload = f"idle java_pid={proc.pid} exit={proc.poll()}\n".encode()
            elif line.startswith("SEND "):
                command = line[5:]
                if proc.poll() is not None:
                    conn.sendall(b"ERR cli process has exited\n")
                    continue
                os.write(master, (command + "\n").encode())
                text = read_until_idle(master, proc)
                append_transcript(state, text)
                payload = text.encode()
            else:
                conn.sendall(b"ERR unknown control command\n")
                continue
            conn.sendall(f"OK {len(payload)}\n".encode() + payload)
        finally:
            conn.close()
        if proc.poll() is not None:
            break


def daemon_main(state, repo, env, classpath):
    os.setsid()
    master, slave = pty.openpty()
    java = str(Path(env["JAVA_HOME"]) / "bin" / "java")
    proc = subprocess.Popen(
        [java, "-cp", classpath, "com.orderdomain.Main"],
        stdin=slave,
        stdout=slave,
        stderr=slave,
        cwd=repo,
        env=env,
        start_new_session=True,
    )
    os.close(slave)
    (state / "daemon.pid").write_text(str(os.getpid()))
    (state / "java.pid").write_text(str(proc.pid))
    text = read_until_idle(master, proc, idle=0.5, timeout=15)
    (state / "transcript.txt").write_text(text)
    if BANNER not in text or HELP_LINE not in text or ALICE not in text or BOB not in text:
        (state / "ready").write_text("fail\n" + text)
        if proc.poll() is None:
            proc.terminate()
        os._exit(1)
    (state / "ready").write_text("ok\n")
    try:
        serve(state, master, proc)
    finally:
        if proc.poll() is None:
            proc.terminate()
        os._exit(0)


def cmd_launch(args):
    run_id = require_run_id(args)
    state = state_dir(run_id)
    repo = repo_root()
    if state.exists():
        java_pid = read_pid(state / "java.pid")
        if pid_alive(java_pid) and "com.orderdomain.Main" in cmdline(java_pid):
            sys.exit(
                f"run {run_id} already has a live CLI pid {java_pid}. "
                "Use another VERIFY_RUN_ID or cleanup this one."
            )
        shutil.rmtree(state)
    state.mkdir(parents=True)
    home = java_home()
    env = os.environ.copy()
    env["JAVA_HOME"] = home
    env["PATH"] = str(Path(home) / "bin") + os.pathsep + env.get("PATH", "")
    classpath = compile_and_classpath(repo, env)
    pid = os.fork()
    if pid == 0:
        daemon_main(state, repo, env, classpath)
        os._exit(0)
    deadline = time.time() + 20
    while time.time() < deadline:
        ready = state / "ready"
        if ready.exists():
            body = ready.read_text()
            if body.startswith("ok"):
                java_pid = read_pid(state / "java.pid")
                print(f"launched run_id={run_id} daemon_pid={pid} java_pid={java_pid} state={state}")
                return
            sys.exit(body)
        waited, _ = os.waitpid(pid, os.WNOHANG)
        if waited:
            transcript = state / "transcript.txt"
            detail = transcript.read_text() if transcript.exists() else ""
            sys.exit(f"daemon exited before ready\n{detail}")
        time.sleep(0.1)
    sys.exit("timed out waiting for the CLI banner")


def socket_request(state, line):
    sock = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
    sock.settimeout(30)
    sock.connect(str(state / "control.sock"))
    sock.sendall((line + "\n").encode())
    header = b""
    while not header.endswith(b"\n"):
        piece = sock.recv(1)
        if not piece:
            sys.exit("control socket closed")
        header += piece
    status = header.decode().rstrip("\n")
    if status.startswith("ERR "):
        sys.exit(status)
    if not status.startswith("OK "):
        sys.exit(f"bad control response: {status}")
    size = int(status.split()[1])
    buf = b""
    while len(buf) < size:
        chunk = sock.recv(size - len(buf))
        if not chunk:
            break
        buf += chunk
    sock.close()
    return buf.decode("utf-8", errors="replace")


def cmd_doctor(args):
    run_id = require_run_id(args)
    state = state_dir(run_id)
    repo = repo_root()
    problems = []
    if not state.is_dir():
        problems.append(f"missing state dir {state}")
    daemon_pid = read_pid(state / "daemon.pid") if state.is_dir() else 0
    java_pid = read_pid(state / "java.pid") if state.is_dir() else 0
    if not pid_alive(daemon_pid) or "drive.py" not in cmdline(daemon_pid):
        problems.append(f"daemon pid {daemon_pid} is not our drive.py")
    java_cmd = cmdline(java_pid)
    if not pid_alive(java_pid) or "com.orderdomain.Main" not in java_cmd or str(repo) not in java_cmd:
        problems.append(f"java pid {java_pid} is not this repo's com.orderdomain.Main ({java_cmd})")
    transcript = ""
    transcript_path = state / "transcript.txt"
    if transcript_path.exists():
        transcript = transcript_path.read_text()
    else:
        problems.append("missing transcript")
    for marker in (BANNER, HELP_LINE, ALICE, BOB):
        if marker not in transcript:
            problems.append(f"transcript missing {marker!r}")
    home = java_home()
    java = str(Path(home) / "bin" / "java")
    version = subprocess.check_output([java, "-version"], stderr=subprocess.STDOUT, text=True)
    if "25" not in version.splitlines()[0]:
        problems.append(f"unexpected java version: {version.splitlines()[0]}")
    if not problems and (state / "control.sock").exists():
        ping = socket_request(state, "PING")
        if f"java_pid={java_pid}" not in ping or "exit=None" not in ping:
            problems.append(f"ping not idle: {ping.strip()}")
    if problems:
        print("doctor FAIL")
        for problem in problems:
            print(f"- {problem}")
        sys.exit(1)
    print("doctor OK")
    print(f"run_id={run_id}")
    print(f"state={state}")
    print(f"daemon_pid={daemon_pid}")
    print(f"java_pid={java_pid}")
    print(f"java={java_cmd}")
    print(f"version={version.splitlines()[0]}")
    print("banner=ORDER DOMAIN CLI v1.0")
    print("accounts=1001 Alice, 1002 Bob")


def cmd_send(args):
    run_id = require_run_id(args)
    state = state_dir(run_id)
    command = args.command
    if command[:1] == ["--"]:
        command = command[1:]
    if not command:
        sys.exit("send needs the CLI line")
    line = " ".join(command)
    text = socket_request(state, "SEND " + line)
    sys.stdout.write(text)


def cmd_save_evidence(args):
    run_id = require_run_id(args)
    state = state_dir(run_id)
    source = state / "transcript.txt"
    if not source.exists():
        sys.exit(f"no transcript at {source}")
    dest = Path(args.path)
    if not dest.is_absolute():
        dest = repo_root() / dest
    dest.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, dest)
    print(f"evidence={dest}")


def terminate_if_ours(pid, marker):
    if not pid_alive(pid):
        return
    command = cmdline(pid)
    if marker not in command:
        print(f"refuse to signal pid {pid}; command={command}")
        return
    os.kill(pid, signal.SIGTERM)
    for _ in range(25):
        if not pid_alive(pid):
            return
        time.sleep(0.1)
    if pid_alive(pid) and marker in cmdline(pid):
        os.kill(pid, signal.SIGKILL)


def cmd_cleanup(args):
    run_id = require_run_id(args)
    state = state_dir(run_id)
    if not state.exists():
        print(f"no state for {run_id}")
        return
    daemon_pid = read_pid(state / "daemon.pid")
    java_pid = read_pid(state / "java.pid")
    terminate_if_ours(daemon_pid, "drive.py")
    terminate_if_ours(java_pid, "com.orderdomain.Main")
    shutil.rmtree(state, ignore_errors=True)
    print(f"cleaned state={state}")
    print("evidence under .cursor/skills/verify-order-domain/artifacts was left in place")


def main():
    parser = argparse.ArgumentParser(description="Drive one isolated order-domain CLI")
    parser.add_argument("--run-id", help="defaults to VERIFY_RUN_ID")
    sub = parser.add_subparsers(dest="cmd", required=True)
    sub.add_parser("launch")
    sub.add_parser("doctor")
    sub.add_parser("cleanup")
    send = sub.add_parser("send")
    send.add_argument("command", nargs=argparse.REMAINDER)
    evidence = sub.add_parser("save-evidence")
    evidence.add_argument("--path", required=True)
    args = parser.parse_args()
    {"launch": cmd_launch, "doctor": cmd_doctor, "send": cmd_send,
     "save-evidence": cmd_save_evidence, "cleanup": cmd_cleanup}[args.cmd](args)


if __name__ == "__main__":
    main()
