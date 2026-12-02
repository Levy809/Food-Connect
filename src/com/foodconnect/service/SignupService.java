/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.service;

/**
 *
 * @author A S P I R E 3
 */

import com.foodconnect.model.Donor;
import com.foodconnect.model.Receiver;
import com.foodconnect.dao.DonorDAO;
import com.foodconnect.dao.ReceiverDAO;

import com.foodconnect.util.DBConnection;
import com.foodconnect.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SignupService {

    private final DonorDAO donorDAO = new DonorDAO();
    private final ReceiverDAO receiverDAO = new ReceiverDAO();

    /**
     * Checks if a phone number is already registered in either donor or
     * receiver tables.
     *
     * @param phone The phone number to check.
     * @return true if the phone is unique (not found), false if it already
     * exists.
     */
    public boolean isPhoneUnique(String phone) {
        String sql = "SELECT phone FROM donor WHERE phone = ? "
                + "UNION "
                + "SELECT phone FROM receiver WHERE phone = ?";

        try (Connection con = DBConnection.getConnection(); PreparedStatement st = con.prepareStatement(sql)) {

            st.setString(1, phone);
            st.setString(2, phone);

            try (ResultSet rs = st.executeQuery()) {
                // If result set has a next row, the phone exists
                return !rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Error checking phone uniqueness: " + e.getMessage());
            return false;
        }
    }

    /**
     * Registers a user based on their role.
     *
     * @param role "donor", "receiver", or "admin"
     * @param name Full Name
     * @param phone Phone Number
     * @param password Plain text password (will be hashed)
     * @param address Address
     * @param nationalId National ID (optional for some roles)
     * @return true if registration successful, false otherwise.
     */
    public boolean registerUser(String role, String name, String phone, String password, String address, String nationalId) {

        // 1. Check Phone Uniqueness (Skip for Admin if they don't use phone)
        if (!role.equalsIgnoreCase("admin")) {
            if (!isPhoneUnique(phone)) {
                System.out.println("Phone number already exists.");
                return false;
            }
        }

        // 2. Hash the password before storing
        String hashedPassword = PasswordUtil.hashPassword(password);

        // 3. Insert based on Role
        try {
            if (role.equalsIgnoreCase("donor")) {
                Donor donor = new Donor(name, phone, address, nationalId, hashedPassword);
                return donorDAO.insertDonor(donor);
            } else if (role.equalsIgnoreCase("receiver")) {
                Receiver receiver = new Receiver(name, phone, address, hashedPassword);
                return receiverDAO.insertReceiver(receiver);
            } else if (role.equalsIgnoreCase("admin")) {
                System.out.println("Admin registration is restricted.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("Error creating user object: " + e.getMessage());
            return false;
        }

        return false;
    }
}