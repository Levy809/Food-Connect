/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.dao;

import com.foodconnect.model.Admin;
import com.foodconnect.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author A S P I R E 3
 */
public class AdminDAO {
    
 public boolean insertAdmin(Admin admin) {
        
        try {
            String sql = "INSERT INTO admin (username,password, fullname) VALUES (?,?,?)";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setString(1,admin.getUsername());
            st.setString(2,admin.getPassword());
            st.setString(3,admin.getFullName());
            
            
            return st.executeUpdate() > 0; 
        }
        
        catch(SQLException e) {
            System.out.print("Admin Register Error " + e.getMessage());
            return false;
        }
    }
        
    public Admin getAdminById(int id) {
        
        try {
            String sql = "SELECT id, username, fullname FROM admin WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Admin (
                    result.getInt("id"),
                    result.getString("username"),
                    result.getString("fullname")
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Admin Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //GetAdminByUsername for Login
    public Admin getAdminByUsername(String username) {
        
        try {
            String sql = "SELECT id, username, password, fullname FROM admin WHERE username = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setString(1,username);
            
            ResultSet result = st.executeQuery();
         
            while(result.next()) {
                return new Admin (
                    result.getInt("id"),
                    result.getString("username"),
                    result.getString("password"),
                    result.getString("fullname")
                );
            }
        }
        
        catch(SQLException e) {
            System.out.print("Get Admin Error: "+ e.getMessage());
        }   
        
        return null; //Not found
    }
    
    //GetAllAdmins
    public List<Admin> getAllAdmins() {
        
        List<Admin> admins = new ArrayList<>();
        String sql = "SELECT id, username FROM admin";
            
        try {
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            ResultSet result = st.executeQuery();
            
            while(result.next()) {
                Admin d = new Admin(
                    result.getInt("id"),
                    result.getString("username"),
                    result.getString("fullname")
                );
                admins.add(d);
            }
        } 
    
        catch(SQLException e) {
            System.out.print("Admin Fetch Error " + e.getMessage());
        }
        
        return admins;
    }
    
    public boolean updateUsername(int id, String newUsername) {
        
        try {
            String sql = "UPDATE admin set username = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setString(1,newUsername);
            st.setInt(2,id);
            
            return st.executeUpdate() > 0;
            
        }
        
        catch(SQLException e) {
            System.out.print("Admin Value Update Error " + e.getMessage());
            return false;
        }
    }
    
    public boolean updatePassword(int id, String hashedPassword) {
        
        try {
            String sql = "UPDATE admin set password = ? WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            
            st.setString(1,hashedPassword);
            st.setInt(2,id);
            
            return st.executeUpdate() > 0;
            
        }
        
        catch(SQLException e) {
            System.out.print("Admin Value Update Error " + e.getMessage());
            return false;
        }
    }
    
     public boolean deleteAdmin(int id) {
        
        try {
            String sql = "DELETE FROM admin WHERE id = ?";
            
            Connection con = DBConnection.getConnection();
            
            PreparedStatement st = con.prepareStatement(sql);
            
            st.setInt(1,id);
            
            return st.executeUpdate() > 0;
        }
        
        catch(SQLException e) {
            System.out.print("Admin Delete Error " + e.getMessage());
            return false;
        }
    }
      
}
    


