package com.orderdomain;

import com.orderdomain.cli.Executor;
import com.orderdomain.model.Account;
import com.orderdomain.service.MatchingEngine;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Buyer
        Account aliceAccount = new Account("Alice");
        // Seller
        Account bobAccount = new Account(("Bob"));

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        MatchingEngine matchingEngine = new MatchingEngine();

        Executor executor = new Executor(accountMap, matchingEngine);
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
