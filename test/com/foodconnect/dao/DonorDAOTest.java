/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.dao;

/**
 *
 * @author A S P I R E 3
 */
import com.foodconnect.model.Donor;


public class DonorDAOTest {
    public static void main(String[] args) {
        DonorDAO dao = new DonorDAO();

        Donor d = new Donor(0, "John", "John Shrestha", "9876543210", "Kathmandu", "12345");
        
       dao.insertDonor(d);

        
    }
}
