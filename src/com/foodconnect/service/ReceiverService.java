/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.service;

/**
 *
 * @author A S P I R E 3
 */

import com.foodconnect.dao.ReceiverDAO;
import com.foodconnect.model.Donation;
import com.foodconnect.model.Pickup;
import com.foodconnect.model.Receiver;
import com.foodconnect.util.PasswordUtil;

import java.util.List;

public class ReceiverService {
    
    private final ReceiverDAO receiverdao = new ReceiverDAO();
    
    //Registration
    public boolean registerReceiver(String name, String phone, String address,String plainPassword) {
          
        //Check if receiver exists with phone number
        if(receiverdao.getReceiverByPhone(phone) != null) {
            return false;
        }
        
        //Password hashing before insertting in db
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        Receiver donor = new Receiver(name, phone, address, hashedPassword);
        
        receiverdao.insertReceiver(donor);
        
        return true;
    }
    
    //Fetch receiver details
    public Receiver getReceiverById(int id) {
        return receiverdao.getReceiverById(id);
    }
    
    //Update receiver details
    public boolean updateReceiverDetails(Receiver receiver) {
        return receiverdao.updateReceiver(receiver);   
    }
    
    //Delete receiver
    public boolean deleteReceiver(int id, String password) {
        
        Receiver receiver = receiverdao.getReceiverById(id);
        
        if (receiver == null) return false;
        
        if(PasswordUtil.checkPassword(password, receiver.getPassword()) == true) {
            return receiverdao.deleteReceiver(id);
        }
        else {
            return false;
        }     
    }
    
    //Update password
    public boolean updatePassword(int id, String oldPassword, String newPassword) {
        
        //Check if password matches the old one
        Receiver receiver = receiverdao.getReceiverById(id);
        
        if(receiver == null) return false;
        
        if(!PasswordUtil.checkPassword(oldPassword, receiver.getPassword())) {
            return false;        
        }
        else{
            String hashed = PasswordUtil.hashPassword(newPassword);
            return receiverdao.updatePassword(id,hashed);
        
        }  
    }
    
    //Donation browsing and requesting logic
   
    DonationService donationService = new DonationService();
    
    //Browsing available donations
    public List<Donation> viewAvailableDonations(){
        return donationService.getAvailableDonations();  
    }
    
    //Making request
    public boolean requestDonation(int donationId, int receiverId) {
        return donationService.requestDonation(donationId, receiverId);
    }
    
    PickupService pickupService = new PickupService();
    
    //View my Pickups
    public List<Pickup> viewMyPickups(int receiverId){
        return pickupService.getPickupByReceiver(receiverId);
    }
}