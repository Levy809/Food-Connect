/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.model;

/**
 *
 * @author A S P I R E 3
 */
import java.time.LocalDate;
public class Item {
    private int id;
    private int donationId;
    private String name;
    private int quantity;
    private String unit;
    private LocalDate expiryDate;
    
    public Item(int id, int donationId, String name, int quantity, String unit, LocalDate expiryDate) {
        this.id = id;
        this.donationId = donationId;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.expiryDate = expiryDate;
    }

    public Item() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    
    //Getters and Setters 
    public int getId() { return id; }
    
    public int getDonationId() { return donationId; }
    
    public String getName() { return name; }
    
    public int getQuantity() { return quantity; }
    
    public String getUnit() { return unit; }
    
    public LocalDate getExpiryDate() { return expiryDate; }   

    public void setDonationId(int donationId) {
        System.out.println("Setting donationId = " + donationId);
        this.donationId = donationId;
        
    }
   
}
