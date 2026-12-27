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
    private final Map<UUID, Object> accountLockMap = new ConcurrentHashMap<>();

    public AccountService(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    public Object accountLock(UUID accountId) {
        return accountLockMap.computeIfAbsent(accountId, k -> new Object());
    }
    public Map<UUID, Object> getAccountLockMap() {
        return accountLockMap;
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
        if (accountId == null || amount <= 0) return false;
        Object accountLock = accountLock(accountId);
        synchronized (accountLock) {
            Account account = getAccountById(accountId);
            if (account == null) return false;
            double newBalance = account.getCashBalance() + amount;
            if (!accountDao.updateBalance(account.getAccountId(), newBalance)) return false;
            return account.deposit(amount);
        }
    }
}
