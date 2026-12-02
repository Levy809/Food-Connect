/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.dao;

import com.foodconnect.model.Item;
import com.foodconnect.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author A S P I R E 3
 */
public class ItemDAO {
    
    //Inserting Item
    public boolean insertItem(Item item) {
        
        try {
            String sql = "INSERT INTO item (donation_id,name,quantity,unit,expiry_date) VALUES (?,?,?,?,?)";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,item.getDonationId());
            st.setString(2,item.getName());
            st.setInt(3,item.getQuantity());
            st.setString(4,item.getUnit());
            st.setDate(5,Date.valueOf(item.getExpiryDate()));//Converting localDate to java sql date so that we can insert as jdbc does not know java time API
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Item Register Error " + e.getMessage());
            return false;
        }
    }
    
    //Get item by Id
    public Item getItemById(int id) {
        
        try {
            String sql = "SELECT * FROM item WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Item (
                    result.getInt("id"),
                    result.getInt("donation_id"),
                    result.getString("name"),
                    result.getInt("quantity"),
                    result.getString("unit"),
                    result.getDate("expiry_date").toLocalDate() //Converting old sql date/time by jdbc toLocalDate
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Item Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //GetAllItems
    public List<Item> getAllItems() {
        
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM item";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Item d = new Item(
                    result.getInt("id"),
                    result.getInt("donation_id"),
                    result.getString("name"),
                    result.getInt("quantity"),
                    result.getString("unit"),
                    result.getDate("expiry_date").toLocalDate() //Converting old sql date/time by jdbc toLocalDate
                );
                items.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Item Fetch Error " + e.getMessage());
        }
        
        return items;
    }
    
    //Get item(s) by DonationId
    public List<Item> getItemByDonationId(int donationId) {
        List<Item> items = new ArrayList<>();
        try {
            String sql = "SELECT * FROM item WHERE donation_id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,donationId);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
               Item item =  new Item (
                    result.getInt("id"),
                    result.getInt("donation_id"),
                    result.getString("name"),
                    result.getInt("quantity"),
                    result.getString("unit"),
                    result.getDate("expiry_date").toLocalDate() //Converting old sql date/time by jdbc toLocalDate
                );
               items.add(item);
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Items Error: "+ e.getMessage());
        }   
        
        return items;
    }
    
    public boolean canDeleteItem(int itemId) {
        String sql = "SELECT d.receiver_id FROM item i JOIN donation d ON i.donation_id = d.id WHERE i.id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getObject("receiver_id") == null; // can delete if receiver_id is null
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false; // default: cannot delete
    }

   
    //Updating item
    public boolean updateItem(Item item) {
        
        try {
            String sql = "UPDATE item set donation_id = ?, name = ?, quantity = ?, unit = ?, expiry_date = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setInt(1,item.getDonationId());
            st.setString(2,item.getName());
            st.setInt(3,item.getQuantity());
            st.setString(4,item.getUnit());
            st.setDate(5,Date.valueOf(item.getExpiryDate()));
            st.setInt(6,item.getId());
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Item Value Update Error " + e.getMessage());
            return false;
        }
    }
    
    //Deleting Item
    public boolean deleteItem(int id) {
        
        try {
            String sql = "DELETE FROM item WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Item Delete Error " + e.getMessage());
            return false;
        }
    }
      
}
    


