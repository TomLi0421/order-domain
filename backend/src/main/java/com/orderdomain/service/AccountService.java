package com.orderdomain.service;

import com.orderdomain.dao.AccountDao;
import com.orderdomain.model.Account;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AccountService {

    private final AccountDao accountDao;
    private final Map<Long, Account> accountMap;

    public AccountService(AccountDao accountDao, Map<Long, Account> accountMap) {
        this.accountDao = accountDao;
        this.accountMap = accountMap;
    }

    public List<Account> getAllAccount() {
        return accountDao.getAllAccounts();
    }

    public Account getAccountById(long accountId) {
        return accountMap.computeIfAbsent(accountId, id -> accountDao.get(id).orElse(null));
    }

    public Account createAccount(String holderName) {
        Account createdAccount = accountDao.create(new Account(holderName)).orElse(null);
        if (createdAccount == null) return null;

        accountMap.put(createdAccount.getAccountId(), createdAccount);
        return createdAccount;
    }

    public Boolean deposit(long accountId, double amount) {
        Account account = accountMap.get(accountId);
        if (!account.deposit(amount)) return false;
        return accountDao.updateBalance(account);
    }
}
