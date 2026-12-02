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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.foodconnect.model.Receiver;
import com.foodconnect.util.DBConnection;

public class ReceiverDAO {
    
    public boolean insertReceiver(Receiver receiver) {
        
        try {
            String sql = "INSERT INTO receiver (name,phone,address,password) VALUES (?,?,?,?)";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setString(1,receiver.getName());
            st.setString(2,receiver.getPhone());
            st.setString(3,receiver.getAddress());
            st.setString(4, receiver.getPassword());
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Receiver Register Error " + e.getMessage());
            return false;
        }
    }
        
    public Receiver getReceiverById(int id) {
        
        try {
            String sql = "SELECT id, name, phone, address FROM receiver WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Receiver (
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("phone"),
                    result.getString("address")
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Receiver Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //For login so also returned password
    public Receiver getReceiverByPhone(String Phone) {
        
        try {
            String sql = "SELECT * FROM receiver WHERE phone = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setString(1,Phone);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Receiver (
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("phone"),
                    result.getString("address"),
                    result.getString("password")
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Donor Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //GetAllReceivers
    public List<Receiver> getAllReceivers() {
        
        List<Receiver> receivers = new ArrayList<>();
        String sql = "SELECT id, name, phone, address FROM receiver";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Receiver d = new Receiver(
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("phone"),
                    result.getString("address")
                );
                receivers.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Receiver Fetch Error " + e.getMessage());
        }
        
        return receivers;
    }
    
    public boolean updateReceiver(Receiver receiver) {
        
        try {
            String sql = "UPDATE receiver set name = ?, phone = ?, address = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setString(1,receiver.getName());
            st.setString(2,receiver.getPhone());
            st.setString(3,receiver.getAddress());
            st.setInt(4,receiver.getId());
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Receiver Value Update Error " + e.getMessage());
            return false;
        }
    }
    
    //Update password
    public boolean updatePassword(int receiverId, String newPassword) {
        
        try {
            String sql = "UPDATE donor set password = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setString(1,newPassword);
            st.setInt(2,receiverId);
            
            return st.executeUpdate()> 0;
        }
        
        catch(SQLException e) {
            System.out.print("Password Update Error " + e.getMessage());
            return false;
        }
    }
    
     public boolean deleteReceiver(int id) {
        
        try {
            String sql = "DELETE FROM receiver WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Receiver Delete Error " + e.getMessage());
            return false;
        }
    }
      
    //Count all receivers
    public int countReceivers() {
        
        try {
            String sql = "SELECT count(*) AS total FROM receiver";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()){
                return result.getInt("total");      
            }

        }
        
        catch(SQLException e) {
            System.out.print("Total Number of Receiver Fetch Error " + e.getMessage());
        }
        return 0;
    }
      
}

    

