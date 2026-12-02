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
import com.foodconnect.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.foodconnect.model.Donor;
import com.foodconnect.util.DBConnection;

public class DonorDAO {
    
    public boolean insertDonor(Donor donor) {
        
        try {
            String sql = "INSERT INTO donor (name, phone, address, national_id, password) VALUES (?,?,?,?,?)";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setString(1,donor.getName());
            st.setString(2,donor.getPhone());
            st.setString(3,donor.getAddress());
            st.setString(4,donor.getNationalId());
            st.setString(5,donor.getPassword());
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Donor Register Error " + e.getMessage());
            return false;
        }
    }
        
    public Donor getDonorById(int id) {
        
        try {
            String sql = "SELECT id, name, phone, address, national_id FROM donor WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Donor (
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("phone"),
                    result.getString("address"),
                    result.getString("national_id")
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Donor Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    public String getDonorNameById(int id) {
        
        try {
            String sql = "SELECT name FROM donor WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            ResultSet result = st.executeQuery();
         
            if(result.next()) {
                    return result.getString("name");
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Donor Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //GetAllDonors
    public List<Donor> getAllDonors() {
        
        List<Donor> donors = new ArrayList<>();
        String sql = "SELECT id, name, phone, address, national_id FROM donor";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Donor d = new Donor(
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("phone"),
                    result.getString("address"),
                    result.getString("national_id")
                );
                donors.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Donor Fetch Error " + e.getMessage());
        }
        
        return donors;
    }
    
    //Used in login so also return Password
    public Donor getDonorByPhone(String Phone) {
        
        try {
            String sql = "SELECT * FROM donor WHERE phone = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setString(1,Phone);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Donor (
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("phone"),
                    result.getString("address"),
                    result.getString("national_id"),
                    result.getString("password")
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Donor Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    public boolean updateDonor(Donor donor) {
        
        try {
            String sql = "UPDATE donor set name = ?, phone = ?, address = ?, national_id = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setString(1,donor.getName());
            st.setString(2,donor.getPhone());
            st.setString(3,donor.getAddress());
            st.setString(4,donor.getNationalId());
            st.setInt(5,donor.getId());
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Donor Value Update Error " + e.getMessage());
            return false;
        }
    }
    
    //Update password
    public boolean updatePassword(int donorId, String newPassword) {
        
        try {
            String sql = "UPDATE donor set password = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setString(1,newPassword);
            st.setInt(2,donorId);
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Password Update Error " + e.getMessage());
            return false;
        }
    }
    
     public boolean deleteDonor(int id) {
        
        try {
            String sql = "DELETE FROM donor WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            return st.executeUpdate() > 0;

        }
        
        catch(SQLException e) {
            System.out.print("Donor Delete Error " + e.getMessage());
            return false;
        }
    }
     
    //Count all donors
    public int countDonors() {
        
        try {
            String sql = "SELECT count(*) AS total FROM donor";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()){
                return result.getInt("total");      
            }

        }
        
        catch(SQLException e) {
            System.out.print("Total Number of Donor Fetch Error " + e.getMessage());
        }
        return 0;
    }
      
}
    

