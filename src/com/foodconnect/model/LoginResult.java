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
public class LoginResult {
   
    private String role;
    private Object user;

    public LoginResult(String role, Object user) {
        this.role = role;
        this.user = user;
    }

    public String getRole() {
        return role;
    }

    public Object getUser() {
        return user;
    }
}
