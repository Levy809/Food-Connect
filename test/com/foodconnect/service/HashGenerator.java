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

    import org.mindrot.jbcrypt.BCrypt;

public class HashGenerator {
    public static void main(String[] args) {
        // The password you WANT to use (e.g., the one currently failing)
        String plainPassword = "sunena123"; 
        
        // Generate the hash
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        
        System.out.println("Plain Text: " + plainPassword);
        System.out.println("BCrypt Hash: " + hashedPassword);
    }
}

