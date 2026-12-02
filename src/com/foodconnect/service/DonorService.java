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

import com.foodconnect.dao.DonorDAO;
import com.foodconnect.model.Donor;
import com.foodconnect.util.PasswordUtil;

public class DonorService {
    
    private final DonorDAO donordao = new DonorDAO(); //Is not changing. Prevents reassignment netbeans recom
    
    //Registration
    public boolean registerDonor(String name, String phone, String address, String nationalId, String plainPassword) {
          
        //Check if donor exists with phone number
        if(donordao.getDonorByPhone(phone) != null) {
            return false;
        }
        
        //Password hashing before insertting in db
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        Donor donor = new Donor(name, phone, address, nationalId, hashedPassword);
        
        donordao.insertDonor(donor);
        
        return true;
    }
    
    //Fetch donor details
    public Donor getDonorById(int id) {
        return donordao.getDonorById(id);
    }
    
    //Fetch donor name for receiver dashboard
    public String getDonorNameById(int id) {
        return donordao.getDonorNameById(id);
    }
    
    //Update donor details
    public boolean updateDonorDetails(Donor donor) {
        return donordao.updateDonor(donor);   
    }
    
    //Delete Donor
    public boolean deleteDonor(int id, String password) {
        
        Donor donor = donordao.getDonorById(id);
        
        if (donor == null) return false;
        
        if(PasswordUtil.checkPassword(password, donor.getPassword()) == true) {
            return donordao.deleteDonor(id);
        }
        else {
            return false;
        }     
    }
    
    //Update password
    public boolean updatePassword(int id, String oldPassword, String newPassword) {
        
        //Check if password matches the old one
        Donor donor = donordao.getDonorById(id);
        
        if(donor == null) return false;
        
        if(!PasswordUtil.checkPassword(oldPassword, donor.getPassword())) {
            return false;        
        }
        else{
            String hashed = PasswordUtil.hashPassword(newPassword);
            return donordao.updatePassword(id,hashed);
        
        }  
    }
}
