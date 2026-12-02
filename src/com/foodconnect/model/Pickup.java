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
import java.time.LocalDateTime;
public class Pickup {
    private int id;
    private int donationId;
    private LocalDateTime pickupTime;
    private String location;
    
    public Pickup(int id, int donationId, LocalDateTime pickupTime, String location) {
        this.id = id;
        this.donationId = donationId;
        this.pickupTime = pickupTime;
        this.location = location;
    }

    
    //Getters and Setters 
    public int getId() { return id; }
    
    public int getDonationId() { return donationId; }
    
    public LocalDateTime getPickupTime() { return pickupTime; }
    
    public String getLocation() { return location; }  
  
}


