/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.model;

/**
 *
 * @author A S P I R E 3
 */
public class Admin {
    private int id;
    private String username;
    private String password;
    private String fullName;
    
    //For fetching admin without password
    public Admin(int id, String username, String fullName) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
    }
    
    //For Login
    public Admin(int id, String username, String password, String fullName) {
        this(id, username, fullName);
        this.password = password;
    }
    
    //For signUp
    public Admin(String username, String password, String fullName) {
        this.username = username;
        this.fullName = fullName;
        this.password = password;
    }
    
    //Getters and Setters?
    
    public int getId() { return id; }    
    public String getUsername() { return username; }  
    public String getPassword() { return password; }  
    public String getFullName() { return fullName; }
}
