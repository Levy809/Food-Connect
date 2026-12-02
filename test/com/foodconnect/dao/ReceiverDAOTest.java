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
import com.foodconnect.model.Receiver;

public class ReceiverDAOTest {
   
    public static void main(String[] args) {
        ReceiverDAO dao = new ReceiverDAO();

        Receiver r = new Receiver(0, "Ram", "Ram Kumar", "9876543321", "Kathmandu");
        
       dao.insertReceiver(r);

        
    }
}