package com.orderdomain.dao;

import com.orderdomain.model.Account;

import java.util.List;

public interface AccountDao {

    List<Account> getAllAccounts();
    Account get(long id);
    void create(Account account);
}
