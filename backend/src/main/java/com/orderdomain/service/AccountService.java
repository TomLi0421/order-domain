package com.orderdomain.service;

import com.orderdomain.dao.AccountDao;
import com.orderdomain.model.Account;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AccountService {

    private final AccountDao accountDao;
    private final Map<UUID, Account> accountMap = new ConcurrentHashMap<>();

    public AccountService(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    public List<Account> getAllAccount() {
        return accountDao.getAllAccounts();
    }

    public Account getAccountById(UUID accountId) {
        if (accountId == null) return null;
        return accountMap.computeIfAbsent(accountId, id -> accountDao.get(id).orElse(null));
    }

    public Account createAccount(String holderName) {
        Account createdAccount = accountDao.create(new Account(holderName)).orElse(null);
        if (createdAccount == null) return null;

        accountMap.put(createdAccount.getAccountId(), createdAccount);
        return createdAccount;
    }

    public Boolean deposit(UUID accountId, double amount) {
        Account account = getAccountById(accountId);
        if (account == null || !account.deposit(amount)) return false;
        return accountDao.updateBalance(account);
    }
}
