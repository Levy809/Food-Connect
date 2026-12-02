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

public class Donation {
    private int id;
    private int donorId;
    private Integer receiverId; //Interger is a wrapper class as int dcannot have null value
    private LocalDateTime donationTime;
    
    public Donation(int id, int donorId, Integer receiverId, LocalDateTime donationTime) {
        this.id = id;
        this.donorId = donorId;
        this.receiverId = receiverId;
        this.donationTime = donationTime;
    }
    
    public Donation(int id, int donorId, LocalDateTime donationTime) {
        this.id = id;
        this.donorId = donorId;
        this.donationTime = donationTime;
    }
    //Getters and Setters 
    public int getId() { return id; }
    
    public int getDonorId() { return donorId; }
    
    public Integer getReceiverId() { return receiverId; }
    
    public LocalDateTime getDonationTime() { return donationTime; }
   
   
}
