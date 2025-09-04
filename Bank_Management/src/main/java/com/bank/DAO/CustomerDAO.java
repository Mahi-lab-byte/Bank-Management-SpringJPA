package com.bank.DAO;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;

import com.bank.entity.Customer;
import com.bank.exception.BankException;
import com.bank.util.JPAUtil;

public class CustomerDAO {

    public void registerCustomer(Customer customer) throws BankException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Check duplicate email
            Long emailCount = em.createQuery(
                    "SELECT COUNT(c) FROM Customer c WHERE c.email = :email", Long.class)
                    .setParameter("email", customer.getEmail())
                    .getSingleResult();

            if (emailCount > 0) {
                throw new BankException("Email already exists!");
            }

            // Check duplicate mobile
            Long mobileCount = em.createQuery(
                    "SELECT COUNT(c) FROM Customer c WHERE c.mobileNumber = :mobile", Long.class)
                    .setParameter("mobile", customer.getMobileNumber())
                    .getSingleResult();

            if (mobileCount > 0) {
                throw new BankException("Mobile number already exists!");
            }

            em.persist(customer);
            tx.commit();
            System.out.println("✅ Customer registered successfully!");

        } catch (BankException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new BankException("Error registering customer: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
    public List<Customer> getAllCustomers() throws BankException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Customer> query = em.createQuery("SELECT c FROM Customer c", Customer.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new BankException("Error fetching customers: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
    public Customer getCustomerById(int customerId) throws BankException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Customer customer = em.find(Customer.class, customerId);
            if (customer == null) {
                throw new BankException("Customer with ID " + customerId + " not found.");
            }
            return customer;
        } catch (Exception e) {
            throw new BankException("Error fetching customer: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
    public void updateCustomer(int customerId, String email, String mobile, String address) throws BankException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Customer customer = em.find(Customer.class, customerId);
            if (customer == null) {
                throw new BankException("Customer with ID " + customerId + " not found.");
            }

            em.getTransaction().begin();
            if (email != null && !email.isEmpty()) {
                customer.setEmail(email);
            }
            if (mobile != null && !mobile.isEmpty()) {
                // validate mobile number India format
                if (!mobile.matches("^[6-9][0-9]{9}$")) {
                    throw new BankException("Invalid mobile number format. Must start with 6-9 and be 10 digits.");
                }
                customer.setMobileNumber(mobile);
            }
            if (address != null && !address.isEmpty()) {
                customer.setAddress(address);
            }
            em.getTransaction().commit();

            System.out.println("✅ Customer updated successfully.");
        } catch (BankException e) {
            throw e;
        } catch (Exception e) {
            throw new BankException("Error updating customer: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
    public void deleteCustomer(int customerId) throws BankException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Customer customer = em.find(Customer.class, customerId);
            if (customer == null) {
                throw new BankException("Customer with ID " + customerId + " not found!");
            }

            em.getTransaction().begin();
            em.remove(customer);
            em.getTransaction().commit();

            System.out.println("✅ Customer deleted successfully.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new BankException("Error deleting customer: " + e.getMessage());
        } finally {
            em.close();
        }
    }
    
}
