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

import com.foodconnect.dao.AdminDAO;
import com.foodconnect.dao.DonorDAO;
import com.foodconnect.dao.ReceiverDAO;
import com.foodconnect.dao.DonationDAO;
import com.foodconnect.dao.PickupDAO;
import com.foodconnect.model.Admin;
import com.foodconnect.model.Donor;
import com.foodconnect.model.Receiver;
import com.foodconnect.model.Donation;
import com.foodconnect.model.Pickup;
import com.foodconnect.util.PasswordUtil;
import java.util.List;

public class AdminService {
    
    private final AdminDAO adminDAO = new AdminDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final ReceiverDAO receiverDAO = new ReceiverDAO();
    private final DonationDAO donationDAO = new DonationDAO();
    private final PickupDAO pickupDAO = new PickupDAO();

    // Admin login handled already in LoginService
    
    //Registration
    public boolean registerAdmin(String username, String plainPassword, String fullName) {
          
        //Check if donor exists with phone number
        if(adminDAO.getAdminByUsername(username) != null) {
            return false;
        }
        
        //Password hashing before insertting in db
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        Admin admin = new Admin(username, hashedPassword, fullName);
        
        adminDAO.insertAdmin(admin);
        
        return true;
    }
    
    // View all donors
    public List<Donor> viewAllDonors() {
        return donorDAO.getAllDonors();
    }

    // View all receivers
    public List<Receiver> viewAllReceivers() {
        return receiverDAO.getAllReceivers();
    }

    // View all donations
    public List<Donation> viewAllDonations() {
        return donationDAO.getAllDonations();
    }

    // View all pickups
    public List<Pickup> viewAllPickups() {
        return pickupDAO.getAllPickups();
    }

    // Remove donor/receiver (in case of misuse)
    public boolean deleteDonor(int donorId) {
        return donorDAO.deleteDonor(donorId);
    }

    public boolean deleteReceiver(int receiverId) {
        return receiverDAO.deleteReceiver(receiverId);
    }

    // Get summary counts for dashboard
    public int totalDonors() {
        return donorDAO.countDonors();
    }

    public int totalReceivers() {
        return receiverDAO.countReceivers();
    }

    public int totalDonations() {
        return donationDAO.countTotalDonation();
    }

    public int totalPickups() {
        return pickupDAO.getTotalPickup();
    }
}

    

