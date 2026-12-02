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
import com.foodconnect.service.DonorService;

public class donor {
    
    public static void main(String[] args){
        DonorService donors = new DonorService();
        donors.registerDonor("John Shrestha", "9876543210", "Kathmandu", "192-13-1-1","12345");
    }
}
