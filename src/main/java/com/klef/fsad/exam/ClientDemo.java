package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.util.Date;

public class ClientDemo {
    
    private static SessionFactory sessionFactory;
    
    static {
        try {
            Configuration config = new Configuration();
            config.configure("hibernate.cfg.xml");
            sessionFactory = config.buildSessionFactory();
        } catch (Exception e) {
            System.err.println("Error initializing Hibernate SessionFactory: " + e);
            e.printStackTrace();
        }
    }
    
    /**
     * I. Insert a new record into the database
     */
    public static int insertInventory(Inventory inventory) {
        Session session = null;
        try {
            session = sessionFactory.openSession();
            session.beginTransaction();
            
            int id = (int) session.save(inventory);
            
            session.getTransaction().commit();
            System.out.println("✓ Inventory inserted successfully with ID: " + id);
            return id;
        } catch (Exception e) {
            if (session != null && session.getTransaction() != null) {
                session.getTransaction().rollback();
            }
            System.err.println("Error inserting inventory: " + e.getMessage());
            e.printStackTrace();
            return -1;
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    
    /**
     * II. Delete the record based on the ID
     */
    public static boolean deleteInventory(int id) {
        Session session = null;
        try {
            session = sessionFactory.openSession();
            session.beginTransaction();
            
            Inventory inventory = session.get(Inventory.class, id);
            if (inventory != null) {
                session.delete(inventory);
                session.getTransaction().commit();
                System.out.println("✓ Inventory with ID " + id + " deleted successfully");
                return true;
            } else {
                session.getTransaction().commit();
                System.out.println("✗ Inventory with ID " + id + " not found");
                return false;
            }
        } catch (Exception e) {
            if (session != null && session.getTransaction() != null) {
                session.getTransaction().rollback();
            }
            System.err.println("Error deleting inventory: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    
    /**
     * Display all inventory records
     */
    public static void displayAllInventory() {
        Session session = null;
        try {
            session = sessionFactory.openSession();
            var inventories = session.createQuery("FROM Inventory", Inventory.class).list();
            
            if (inventories.isEmpty()) {
                System.out.println("No inventory records found.");
            } else {
                System.out.println("\n========== All Inventory Records ==========");
                for (Inventory inv : inventories) {
                    System.out.println(inv);
                }
                System.out.println("==========================================\n");
            }
        } catch (Exception e) {
            System.err.println("Error retrieving inventory: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    
    /**
     * Main method to demonstrate insert and delete operations
     */
    public static void main(String[] args) {
        System.out.println("========== Inventory Management System ==========\n");
        
        // I. Insert new records
        System.out.println("--- Inserting Inventory Records ---");
        Inventory inv1 = new Inventory("Laptop", "Dell XPS 13", new Date(), "In Stock", 10, 1299.99);
        int id1 = insertInventory(inv1);
        
        Inventory inv2 = new Inventory("Mouse", "Logitech M705", new Date(), "In Stock", 50, 29.99);
        int id2 = insertInventory(inv2);
        
        Inventory inv3 = new Inventory("Keyboard", "Mechanical RGB", new Date(), "In Stock", 25, 89.99);
        int id3 = insertInventory(inv3);
        
        // Display all records
        displayAllInventory();
        
        // II. Delete a record
        System.out.println("--- Deleting Inventory Record ---");
        if (id2 > 0) {
            deleteInventory(id2);
        }
        
        // Display remaining records
        displayAllInventory();
        
        System.out.println("========== Demo Completed ==========");
    }
}
