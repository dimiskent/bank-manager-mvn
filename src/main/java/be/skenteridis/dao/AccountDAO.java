package be.skenteridis.dao;

import be.skenteridis.model.Account;
import be.skenteridis.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;

public class AccountDAO {
    private final Connection connection;
    public AccountDAO() {
        try {
            connection = DBUtil.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Can't connect to database: " + e.getMessage());
        }
    }
    private final Logger logger = LoggerFactory.getLogger(AccountDAO.class);
    public Account getAccountByID(int id) {
        Account account = null;
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM accounts WHERE id = ?")) {
            statement.setInt(1, id);
            ResultSet set = statement.executeQuery();
            if(set.next())
                account = new Account(id, set.getString("owner"), set.getDouble("balance"));
            else logger.warn("Account not found!");
        } catch (SQLException e) {
            logger.error("Couldn't fetch user: {}", e.getMessage());
        }
        return account;
    }
    public void createAccount(String name) {
        try(PreparedStatement statement = connection.prepareStatement("INSERT INTO accounts(name) VALUES(?)")) {
            statement.setString(1, name);
            if(statement.executeUpdate() > 0) logger.info("Account {} created!", name);
            else logger.warn("Couldn't create account!");
        } catch (SQLException e) {
            logger.error("Couldn't create account due to an error: {}", e.getMessage());
        }
    }
    public void updateBalance(int id, double balance) {
        try(PreparedStatement statement = connection.prepareStatement("UPDATE accounts SET balance = ? WHERE id = ?")) {
            statement.setDouble(1, balance);
            statement.setInt(2, id);
            if(statement.executeUpdate() > 0) logger.info("Balance updated successfully!");
            else logger.warn("Balance wasn't updated.");
        } catch (SQLException e) {
            logger.error("Couldn't update balance due to an error: {}", e.getMessage());
        }
    }
    public void withdraw(int id, double amount) {
        try {
            connection.setAutoCommit(false);
            Account account = getAccountByID(id);
            if(account == null) throw new SQLException("Account doesn't seem to exist!");
            if(account.amount() < amount) throw new SQLException("Insufficient funds!");
            updateBalance(id, account.amount()-amount);
            connection.commit();
        } catch (SQLException e) {
            logger.error("Couldn't process withdraw! {}", e.getMessage());
            logger.info("Rolling back...");
            try {
                connection.rollback();
            } catch (Exception ex) {
                logger.error("Couldn't roll back! {}", ex.getMessage());
            }
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                logger.error("Couldn't disable transaction mode! {}", e.getMessage());
            }
        }
    }
    public void deposit(int id, double amount) {
        Account account = getAccountByID(id);
        if(account == null) return;
        updateBalance(id, account.amount()+amount);
    }

    public void transfer(int fromID, int toID, double amount) {
        try(PreparedStatement statement = connection.prepareStatement("UPDATE accounts SET balance = ? WHERE id = ?")) {
            connection.setAutoCommit(false);
            Account account1 = getAccountByID(fromID);
            Account account2 = getAccountByID(toID);
            if(account1 == null || account2 == null) throw new SQLException("Accounts don't exist?");
            if(account1.amount() < amount) throw new SQLException("Insufficient funds!");

            statement.setInt(2, fromID);
            statement.setDouble(1,account1.amount()-amount);
            if(statement.executeUpdate() > 0) logger.info("Withdrew from account 1");
            else throw new SQLException("Couldn't withdraw from account 1");

            statement.setInt(2, toID);
            statement.setDouble(1,account2.amount()+amount);
            if(statement.executeUpdate() > 0) logger.info("Deposited to account 2");
            else throw new SQLException("Couldn't deposit to account 2");

            connection.commit();
        } catch (SQLException e) {
            logger.error("Couldn't transfer due to an error: {}", e.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                logger.error("Couldn't stop transfer transaction! {}", e.getMessage());
            }
        }
    }
}