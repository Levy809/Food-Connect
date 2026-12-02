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
import com.foodconnect.model.Admin;
public class AdminDAOTest {
    public static void main(String[] args) {
        AdminDAO dao = new AdminDAO();
        Admin a = new Admin(1,"admin","12345");
        dao.insertAdmin(a);
    }
}
