package com.orderdomain.dao;

import com.orderdomain.model.Account;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountDao {

    List<Account> getAllAccounts();
    Optional<Account> get(UUID id);
    Optional<Account> create(Account account);
    boolean updateBalance(UUID accountId, double balance);
}
