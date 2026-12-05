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
        return accountDao.get(accountId);
    }

    public Account createAccount(String holderName) {
        Account account = new Account(holderName);
        accountDao.create(account);
        return account;
    };
}
