package com.orderdomain;

import com.orderdomain.cli.Executor;
import com.orderdomain.model.Account;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Account account = new Account("Alice");
        Executor executor = new Executor(account);
        executor.init();

        Scanner scanner = new Scanner(System.in);
        boolean exit = false;
        while (!exit) {
            System.out.print("> ");
            String line = scanner.nextLine().trim().toUpperCase();
            exit = executor.dispatchCommand(line);
        }
    }
}
