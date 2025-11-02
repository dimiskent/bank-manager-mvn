package be.skenteridis.app;

import be.skenteridis.service.AccountService;
import be.skenteridis.util.InputUtil;

public class App {
    public static void main(String[] args) {
        AccountService service = new AccountService();
        InputUtil input = new InputUtil();
        boolean running = true;
        do {
            System.out.println("Bank Manager");
            System.out.println("""
                    0) Exit
                    1) Create Account
                    2) Withdraw
                    3) Deposit
                    4) Transfer""");
            switch (input.getInt("Choice")) {
                case 0 -> running = false;
                case 1 -> service.createAccount(input.getValidString("Holder's name"));
                case 2 -> service.withdraw(input.getInt("Account ID"), input.getDouble("Amount"));
                case 3 -> service.deposit(input.getInt("Account ID"), input.getDouble("Amount"));
                case 4 -> service.transfer(
                        input.getInt("Source Account ID"),
                        input.getInt("Target Account ID"),
                        input.getDouble("Amount to transfer")
                );
                default -> System.out.println("Invalid");
            }
        } while (running);
        input.close();
    }
}
