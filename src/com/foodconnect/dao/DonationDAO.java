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
//Importing donation and dbConnection 
import com.foodconnect.model.Donation;
import com.foodconnect.util.DBConnection;

//Importing sql and arraylist
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonationDAO {
    
  //We need the doantion Id for items to coordinate So er return the generated donation Id  
  public int insertDonationAndReturnID(int donorId) {
        
        try {
            String sql = "INSERT INTO donation (donor_id) VALUES (?)";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            st.setInt(1,donorId);
            //No receiver_id as receiver not known when donation is made
            //Does not need donation_time as it is auto generated
            
            st.executeUpdate();
            
            ResultSet rs = st.getGeneratedKeys();
            while(rs.next()) {
                return rs.getInt(1); //Donation_id
            }
        }
        
        catch(SQLException e) {
            System.out.println("Donation Register Error " + e.getMessage());
        }
        return -1; //failure
    }
     
  
    //Using donation Id
    public Donation getDonationById(int id) {
        
        try {
            String sql = "SELECT * FROM donation WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Donation (
                    result.getInt("id"),
                    result.getInt("donor_id"),
                    result.getObject("receiver_id", Integer.class), //can be null
                    result.getTimestamp("donation_time").toLocalDateTime()//Converting old sql Timestamp by jdbc toLocalDateTime
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Donation Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //Using donor Id
    public List<Donation> getDonationByDonor(int donorId) {
        
        List<Donation> donationsByDonor = new ArrayList<>();
        
        try {
            String sql = "SELECT * FROM donation WHERE donor_id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,donorId);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                Donation d = new Donation (
                    result.getInt("id"),
                    result.getInt("donor_id"),
                    result.getObject("receiver_id", Integer.class), //Can be null
                    result.getTimestamp("donation_time").toLocalDateTime()//Converting old sql Timestamp by jdbc toLocalDateTime
                );
                donationsByDonor.add(d);
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Donation Error: "+ e.getMessage());
        }   
        
        return donationsByDonor;
    }
    
    //Using receiver Id
    public List<Donation> getDonationByReceiver(int receiverId) {
        
        List<Donation> donationsByReceiver = new ArrayList<>();
        
        try {
            String sql = "SELECT * FROM donation WHERE receiver_id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,receiverId);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                Donation d = new Donation (
                    result.getInt("id"),
                    result.getInt("donor_id"),
                    result.getObject("receiver_id", Integer.class), //Can be null
                    result.getTimestamp("donation_time").toLocalDateTime()//Converting old sql Timestamp by jdbc toLocalDateTime
                );
                donationsByReceiver.add(d);
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Donation Error: "+ e.getMessage());
        }   
        
        return donationsByReceiver;
    }
    
    //GetAllDonations
    public List<Donation> getAllDonations() {
        
        List<Donation> donations = new ArrayList<>();
        String sql = "SELECT * FROM donation";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Donation d = new Donation(
                    result.getInt("id"),
                    result.getInt("donor_id"),
                    result.getObject("receiver_id", Integer.class), //Can be null
                    result.getTimestamp("donation_time").toLocalDateTime()//Converting old sql Timestamp by jdbc toLocalDateTime
                );
                donations.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Donation Fetch Error " + e.getMessage());
        }
        
        return donations;
    }
    
    //Updating donation
    public boolean updateDonation(Donation donation) {
        
        try {
            String sql = "UPDATE donation set donor_id = ?, receiver_id = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setInt(1,donation.getDonorId());
            st.setInt(2,donation.getReceiverId());
            st.setInt(3,donation.getId());
            //Donation_time is default so no update
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Donation Value Update Error " + e.getMessage());
            return false;
        }
    }
    
    //Deleting a donation
    public boolean deleteDonation(int id) {
        
        try {
            String sql = "DELETE FROM donation WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Donation Delete Error " + e.getMessage());
            return false;
        }
    }
    
    //Total Donations
    public int countTotalDonation(){
        
        try {
            String sql = "SELECT count(*) AS total FROM Donation";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
                        
            ResultSet r = st.executeQuery();
            
            while(r.next()){
                return r.getInt("total");           
            }
        }
        catch(SQLException e) {
            System.out.print("Number of Donation Retreive Error " + e.getMessage());
        }   
        return 0; 
    }
    
    //For My Pickup
    public int getTotalDonationByDonor(int DonorId){
        
        try {
            String sql = "SELECT count(*) AS total FROM Donation WHERE donor_id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1, DonorId);
            
            ResultSet r = st.executeQuery();
            
            while(r.next()){
                return r.getInt("total");           
            }
        }
        catch(SQLException e) {
            System.out.print("Total Donations by Donor Error " + e.getMessage());
        }   
        return 0; 
    }
    
    //For available donations
    public List<Donation> getAvailableDonations(){
        
        List<Donation> donations = new ArrayList<>();
        
        try {
            String sql = "SELECT id, donor_id, donation_time FROM Donation WHERE receiver_id IS NULL";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet r = st.executeQuery();
            
            while(r.next()) {
                Donation d = new Donation(
                    r.getInt("id"),
                    r.getInt("donor_id"),
                    r.getTimestamp("donation_time").toLocalDateTime()//Converting old sql Timestamp by jdbc toLocalDateTime
                );
                donations.add(d);
            }          
        }
        catch(SQLException e) {
            System.out.print("Available Donations List Fetch Error " + e.getMessage());
        }   
       return donations;
    }
    
    //Assign receiverID
    public boolean assignReceiver(int donationId, int receiverId) {
        
        try {
            String sql = "UPDATE donation set receiver_id = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,donationId);
            st.setInt(2,receiverId);
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Assigning receiver Error " + e.getMessage());
            return false;
        }
    }
}
    

