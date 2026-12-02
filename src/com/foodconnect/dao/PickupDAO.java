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
//Importing pickup and dbConnection
import com.foodconnect.model.Pickup; 
import com.foodconnect.util.DBConnection;

//Importing sql and arraylist
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PickupDAO {
    public boolean insertPickup(Pickup pickup) {
        
        try {
            String sql = "INSERT INTO pickup (donation_id,time,location) VALUES (?,?,?)";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1, pickup.getDonationId());
            st.setTimestamp(2, Timestamp.valueOf(pickup.getPickupTime()));//Converting localDate to java sql Timestamp so that we can insert as jdbc does not know java time API
            st.setString(3, pickup.getLocation());
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Pickup Register Error " + e.getMessage());
            return false;
        }
    }
        
    public Pickup getPickupById(int id) {
        
        try {
            String sql = "SELECT * FROM pickup WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Pickup (
                    result.getInt("id"),
                    result.getInt("donation_id"),
                    result.getTimestamp("time").toLocalDateTime(), //Converting old sql date/time by jdbc toLocalDateTime
                    result.getString("location")
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Pickup Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //Get pickups by receiverId
    public List<Pickup> getPickupsByReceiver(int receiverId) {
        
        List<Pickup> pickups = new ArrayList<>();
        String sql = "SELECT p.* FROM pickup p JOIN donation d ON p.donation_id = d.id WHERE d.receiver_id = ?";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1, receiverId);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Pickup d = new Pickup(
                    result.getInt("id"),
                    result.getInt("donation_id"),
                    result.getTimestamp("time").toLocalDateTime(), //Converting old sql date/time by jdbc toLocalDateTime
                    result.getString("location")
                );
                pickups.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Pickup by Receiver Fetch Error " + e.getMessage());
        }
        
        return pickups;
    }
    
    //GetAllPickups
    public List<Pickup> getAllPickups() {
        
        List<Pickup> pickups = new ArrayList<>();
        String sql = "SELECT * FROM pickup";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Pickup d = new Pickup(
                    result.getInt("id"),
                    result.getInt("donation_id"),
                    result.getTimestamp("time").toLocalDateTime(), //Converting old sql date/time by jdbc toLocalDateTime
                    result.getString("location")
                );
                pickups.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Pickup Fetch Error " + e.getMessage());
        }
        
        return pickups;
    }
    
    //Updating Pickup
    public boolean updatePickup(Pickup pickup) {
        
        try {
            String sql = "UPDATE pickup set donation_id = ?, time = ?, location = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setInt(1,pickup.getDonationId());
            st.setTimestamp(2,Timestamp.valueOf(pickup.getPickupTime()));
            st.setString(3,pickup.getLocation());
            st.setInt(4,pickup.getId());
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Pickup Value Update Error " + e.getMessage());
            return false;
        }
    }
    
    //Get Pickups by Donor
    public List<Pickup> getPickupsByDonor(int donorId) {
        
        List<Pickup> pickups = new ArrayList<>();
        String sql = "SELECT p.* FROM pickup p JOIN donation d on p.donation_id = d.id WHERE d.donor_id = ?";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1, donorId);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Pickup d = new Pickup(
                    result.getInt("id"),
                    result.getInt("donation_id"),
                    result.getTimestamp("time").toLocalDateTime(), //Converting old sql date/time by jdbc toLocalDateTime
                    result.getString("location")
                );
                pickups.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Pickup Fetch Error " + e.getMessage());
        }
        
        return pickups;
    }
    
    
    //Deleting Pickup
    public boolean deletePickup(int id) {
        
        try {
            String sql = "DELETE FROM pickup WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Pickup Delete Error " + e.getMessage());
            return false;
        }
    }
    
    //Total Pickups
    public int getTotalPickup(){
        
        try {
            String sql = "SELECT count(*) AS total FROM Pickup";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
                        
            ResultSet r = st.executeQuery();
            
            while(r.next()){
                return r.getInt("total");           
            }
        }
        catch(SQLException e) {
            System.out.print("Number of Pickup Retreive Error " + e.getMessage());
        }   
        return 0; 
    }
    
    //For My Pickup
    public int getTotalPickupByDonation(int DonationId){
        
        try {
            String sql = "SELECT count(*) AS total FROM Pickup WHERE donation_id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1, DonationId);
            
            ResultSet r = st.executeQuery();
            
            while(r.next()){
                return r.getInt("total");           
            }
        }
        catch(SQLException e) {
            System.out.print("Total Pickups by Donor Error " + e.getMessage());
        }   
        return 0; 
    }
      
}
