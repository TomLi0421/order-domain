package com.orderdomain.service;

import com.orderdomain.dao.AccountDao;
import com.orderdomain.model.Account;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    private final AccountDao accountDao;

    public AccountService(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    public List<Account> getAllAccount() {
        return accountDao.getAllAccounts();
    }

    public Account getAccountById(long accountId) {
        return accountDao.get(accountId).orElse(null);
    }

    public Account createAccount(String holderName) {
        Account account = new Account(holderName);
        accountDao.create(account);
        return account;
    };

    public Boolean deposit(long accountId, double amount) {
        Account account = accountDao.get(accountId).orElse(null);
        if (account == null || !account.deposit(amount)) return false;
        return accountDao.updateBalance(account);
    }
}
