package be.skenteridis.service;

import be.skenteridis.dao.AccountDAO;
import be.skenteridis.model.Account;

public class AccountService {
    private final AccountDAO dao = new AccountDAO();
    public Account getAccountByID(int id) {
        return dao.getAccountByID(id);
    }
    public void withdraw(int id, double amount) {
        dao.withdraw(id, amount);
    }
    public void deposit(int id, double amount) {
        dao.deposit(id, amount);
    }
    public void transfer(int fromID, int toID, double amount) {
        dao.transfer(fromID, toID, amount);
    }
    public void createAccount(String name) {
        dao.createAccount(name);
    }
}
