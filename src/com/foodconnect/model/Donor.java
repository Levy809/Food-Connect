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
public class Donor {
    private int id;
    private String name;
    private String phone;
    private String address;
    private String nationalId;
    private String password;
    
     //Constructor for registering when id is still not created
    public Donor(String name, String phone, String address, String nationalId, String password) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.nationalId = nationalId;
        this.password = password;
    }
    
    //Constructor without password safe for dashboard and others like displaying from reading from database
    public Donor(int id, String name, String phone, String address, String nationalId) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.nationalId = nationalId;
    }
    
    //When also required password like for login (overloading)
    public Donor(int id, String name, String phone, String address, String nationalId, String password) {
        this(id,name,phone,address,nationalId); //Reuses the previous constructor
        this.password = password;
    }
    
    //Getters
    public int getId() { return id; }
    
    public String getName() { return name; }
    
    public String getPhone() { return phone; }
    
    public String getAddress() { return address; }
    
    public String getNationalId() { return nationalId; }
    
    public String getPassword() { return password; }
    
    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

