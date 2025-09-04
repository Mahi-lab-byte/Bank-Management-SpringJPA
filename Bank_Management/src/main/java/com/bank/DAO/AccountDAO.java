package com.bank.DAO;

import javax.persistence.EntityManager;

import com.bank.entity.Account;
import com.bank.entity.Customer;
import com.bank.exception.BankException;
import com.bank.util.JPAUtil;

public class AccountDAO {

    public void createAccount(int customerId, double initialBalance, String type) throws BankException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Customer customer = em.find(Customer.class, customerId);
            if (customer == null) {
                throw new BankException("Customer with ID " + customerId + " not found!");
            }

            Account account = new Account(customer, initialBalance, type);

            em.getTransaction().begin();
            em.persist(account);
            em.getTransaction().commit();

            System.out.println("✅ Account created successfully: " + account);
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new BankException("Error creating account: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
    public void deposit(int accountId, double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Deposit amount must be greater than 0.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Account account = em.find(Account.class, accountId);
            if (account == null) {
                throw new BankException("Account with ID " + accountId + " not found!");
            }

            em.getTransaction().begin();
            account.setBalance(account.getBalance() + amount);
            em.getTransaction().commit();

            System.out.println("✅ Deposit successful. New Balance = " + account.getBalance());
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new BankException("Error depositing: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
    public void withdraw(int accountId, double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Withdraw amount must be greater than 0.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Account account = em.find(Account.class, accountId);
            if (account == null) {
                throw new BankException("Account with ID " + accountId + " not found!");
            }

            if (account.getBalance() < amount) {
                throw new BankException("Insufficient balance! Current Balance = " + account.getBalance());
            }

            em.getTransaction().begin();
            account.setBalance(account.getBalance() - amount);
            em.getTransaction().commit();

            System.out.println("✅ Withdrawal successful. New Balance = " + account.getBalance());
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new BankException("Error withdrawing: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
    public void transferFunds(int fromAccId, int toAccId, double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Transfer amount must be greater than 0.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Account fromAccount = em.find(Account.class, fromAccId);
            Account toAccount = em.find(Account.class, toAccId);

            if (fromAccount == null) {
                throw new BankException("Source account with ID " + fromAccId + " not found!");
            }
            if (toAccount == null) {
                throw new BankException("Destination account with ID " + toAccId + " not found!");
            }
            if (fromAccount.getBalance() < amount) {
                throw new BankException("Insufficient balance in source account! Current Balance = " + fromAccount.getBalance());
            }

            em.getTransaction().begin();
            fromAccount.setBalance(fromAccount.getBalance() - amount);
            toAccount.setBalance(toAccount.getBalance() + amount);
            em.getTransaction().commit();

            System.out.println("✅ Transfer successful! " + amount + " transferred from Account " + fromAccId + " to Account " + toAccId);
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new BankException("Error transferring funds: " + e.getMessage());
        } finally {
            em.close();
        }
    }

}