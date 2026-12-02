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
public class Receiver {
    private int id;
    private String name;
    private String phone;
    private String address;
    private String password;
    
    //For registration when id is still not created
    public Receiver(String name, String phone, String address, String password) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.password = password;
    }
    
    //Without password for security
    public Receiver(int id, String name, String phone, String address) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
    }
    
    //When password is needed (Overloading)
    public Receiver(int id, String name, String phone, String address, String password) {
        this(id,name,phone,address); //Reuses the previous Constructor
        this.password = password;
    }
    
    //Getters and Setters 
    public int getId() { return id; }
    
    public String getName() { return name; }
    
    public String getPhone() { return phone; }
    
    public String getAddress() { return address; }
    
    public String getPassword() { return password; }
    
    
}