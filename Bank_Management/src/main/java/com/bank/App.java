package com.bank;

import com.bank.DAO.AccountDAO;
import com.bank.DAO.CustomerDAO;
import com.bank.entity.Customer;
import com.bank.exception.BankException;

import java.util.List;
import java.util.Scanner;

public class App 
{
    public static void main(String[] args) 
    {
        Scanner sc = new Scanner(System.in);
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();

        while (true) 
        {
            System.out.println("\n=== Bank Management System ===");
            System.out.println("1. Register Customer");
            System.out.println("2. View All Customers");
            System.out.println("3. Search Customer by ID");
            System.out.println("4. Update Customer");
            System.out.println("5. Delete Customer");
            System.out.println("6. Create Account");
            System.out.println("7. Deposit");
            System.out.println("8. Withdraw");
            System.out.println("9. Transfer Funds");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) 
            {
                case 1:
                	try 
                	{
                	    System.out.print("Enter first name: ");
                	    String firstName = sc.nextLine().trim();
                	    if(!firstName.matches("^[A-Za-z]+$")) 
                	    {
                	        throw new BankException("First name must contain only letters.");
                	    }

                	    System.out.print("Enter last name: ");
                	    String lastName = sc.nextLine().trim();
                	    if(!lastName.matches("^[A-Za-z]+$")) 
                	    {
                	        throw new BankException("Last name must contain only letters.");
                	    }

                	    System.out.print("Enter email: ");
                	    String email = sc.nextLine().trim();
                	    if(!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))
                	    {
                	        throw new BankException("Invalid email format.");
                	    }

                	    System.out.print("Enter mobile number: ");
                	    String mobile = sc.nextLine().trim();
                	    if(!mobile.matches("^[6-9][0-9]{9}$")) 
                	    {
                	        throw new BankException("Mobile number must start with 6-9 and be 10 digits long.");
                	    }

                	    System.out.print("Enter address: ");
                	    String address = sc.nextLine().trim();
                	    if(address.isEmpty()) 
                	    {
                	        throw new BankException("Address cannot be empty.");
                	    }

                	    Customer customer = new Customer(firstName, lastName, email, mobile, address);
                	    customerDAO.registerCustomer(customer);

                	} 
                	catch(BankException e) 
                	{
                	    System.out.println("❌ " + e.getMessage());
                	}
                	break;
                	
                case 2:
                    try {
                        List<Customer> customers = customerDAO.getAllCustomers();
                        if (customers.isEmpty()) {
                            System.out.println("⚠ No customers found.");
                        } else {
                            System.out.println("===== Customer List =====");
                            for (Customer c : customers) {
                                System.out.println("ID: " + c.getCustomerId() +
                                                   ", Name: " + c.getFirstName() + " " + c.getLastName() +
                                                   ", Email: " + c.getEmail() +
                                                   ", Mobile: " + c.getMobileNumber() +
                                                   ", Address: " + c.getAddress());
                            }
                        }
                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    }
                    break;
                    
                case 3:
                    try {
                        System.out.print("Enter customer ID: ");
                        int customerId = Integer.parseInt(sc.nextLine());

                        Customer customer = customerDAO.getCustomerById(customerId);

                        System.out.println("===== Customer Details =====");
                        System.out.println("ID: " + customer.getCustomerId());
                        System.out.println("Name: " + customer.getFirstName() + " " + customer.getLastName());
                        System.out.println("Email: " + customer.getEmail());
                        System.out.println("Mobile: " + customer.getMobileNumber());
                        System.out.println("Address: " + customer.getAddress());

                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("⚠ Invalid ID format.");
                    }
                    break;
                    
                case 4:
                    try {
                        System.out.print("Enter customer ID to update: ");
                        int customerId = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter new email (leave blank to keep unchanged): ");
                        String email = sc.nextLine();

                        System.out.print("Enter new mobile (leave blank to keep unchanged): ");
                        String mobile = sc.nextLine();

                        System.out.print("Enter new address (leave blank to keep unchanged): ");
                        String address = sc.nextLine();

                        customerDAO.updateCustomer(customerId, email, mobile, address);

                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("⚠ Invalid ID format.");
                    }
                    break;
                    
                case 5:
                    try {
                        System.out.print("Enter customer ID to delete: ");
                        int id = sc.nextInt();
                        sc.nextLine(); // consume newline

                        customerDAO.deleteCustomer(id);
                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    }
                    break;
                    
                case 6:
                    try {
                        System.out.print("Enter customer ID: ");
                        int custId = sc.nextInt();
                        System.out.print("Enter initial balance: ");
                        double balance = sc.nextDouble();
                        sc.nextLine(); // consume newline
                        System.out.print("Enter account type (Savings/Current): ");
                        String type = sc.nextLine();

                        accountDAO.createAccount(custId, balance, type);
                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    }
                    break;
                    
                case 7:
                    try {
                        System.out.print("Enter account ID: ");
                        int accId = sc.nextInt();
                        System.out.print("Enter deposit amount: ");
                        double amount = sc.nextDouble();

                        accountDAO.deposit(accId, amount);
                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    }
                    break;
                    
                case 8:
                    try {
                        System.out.print("Enter account ID: ");
                        int accId = sc.nextInt();
                        System.out.print("Enter withdraw amount: ");
                        double amount = sc.nextDouble();

                        accountDAO.withdraw(accId, amount);
                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    }
                    break;
                    
                case 9:
                    try {
                        System.out.print("Enter Source Account ID: ");
                        int fromAcc = sc.nextInt();
                        System.out.print("Enter Destination Account ID: ");
                        int toAcc = sc.nextInt();
                        System.out.print("Enter Transfer Amount: ");
                        double amount = sc.nextDouble();

                        accountDAO.transferFunds(fromAcc, toAcc, amount);
                    } catch (BankException e) {
                        System.out.println("❌ " + e.getMessage());
                    }
                    break;
                    
                    
                case 0:
                    System.out.println("Exiting...");
                    sc.close();
                    return;

                default:
                    System.out.println("❌ Invalid choice");
            }
        }
    }
}
