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
import com.foodconnect.dao.DonationDAO;
import com.foodconnect.model.Donation;
import com.foodconnect.model.Item;
import java.util.List;

public class DonationService {
    
    DonationDAO donationdao = new DonationDAO();
    ItemService itemService = new ItemService();
    //Total donations in Dashboard of Donor and Receiver
    public int totalDonations(){
        return donationdao.countTotalDonation();  
    }
    
    //Donating food
    public boolean donateFood(int donorId, List<Item> items) {

        // 1. Create donation
        int donationId = donationdao.insertDonationAndReturnID(donorId);
        if (donationId == -1) return false;

        // 2. Insert items
        for (Item item : items) {
            item.setDonationId(donationId);
            if (!itemService.addItem(item)) {
                return false;
            }
        }

        return true;
    }
    
    //My Donations in Donor Dashboard
    public List<Donation> MyDonation(int DonorId){
        
        return donationdao.getDonationByDonor(DonorId);
    }
    
    //Available Donations
    public List<Donation> getAvailableDonations(){   
        return donationdao.getAvailableDonations();
    }
    
    //request donation assign receiver
    public boolean requestDonation(int donationId, int receiverId) {
        return donationdao.assignReceiver(donationId, receiverId); 
    }
           // manage items?
    
    //Get donation using donation Id for pickup to make the link
    public Donation getDonationById(int donationId){
        return donationdao.getDonationById(donationId);
    }

}
