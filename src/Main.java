import java.util.Objects;
import java.util.Scanner;

public class Main {
    static void main(String[] args) {
        Account account = new Account("Alice");
        Executor executor = new Executor(account);
        executor.init();

        Scanner scanner = new Scanner(System.in);
        while (!Objects.equals(executor.getCommand(), "EXIT")) {
            System.out.print("> ");
            executor.setCommand(scanner.nextLine().trim().toUpperCase());
            executor.dispatchCommand();
        }
    }
}
