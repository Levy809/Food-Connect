/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.util;

import com.foodconnect.util.DBConnection;

/**
 *
 * @author A S P I R E 3
 */
public class TestConnection {
    public static void main(String args[]) {
        if(null== DBConnection.getConnection()) {
            System.out.print("Failed to Connect");
        } else {
            System.out.print("Database Connection Successful");
        }
    }
            
}
