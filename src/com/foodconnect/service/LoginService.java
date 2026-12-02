package com.foodconnect.service;

import com.foodconnect.dao.AdminDAO;
import com.foodconnect.dao.DonorDAO;
import com.foodconnect.dao.ReceiverDAO;
import com.foodconnect.model.Admin;
import com.foodconnect.model.Donor;
import com.foodconnect.model.LoginResult;
import com.foodconnect.model.Receiver;
import com.foodconnect.util.PasswordUtil;

public class LoginService {
    
    AdminDAO admindao = new AdminDAO();
    DonorDAO donordao = new DonorDAO();
    ReceiverDAO receiverdao = new ReceiverDAO();
    
    public LoginResult login(String username, String inputPassword) {
        
       Admin admin = admindao.getAdminByUsername(username);
       
       if(admin != null && PasswordUtil.checkPassword(inputPassword, admin.getPassword()))
       {
           //open admin Dashboard
           return new LoginResult("admin", admin);
       }
       
       Donor donor = donordao.getDonorByPhone(username);
       
       if(donor != null && PasswordUtil.checkPassword(inputPassword,donor.getPassword()))
       {
           //open Donor Dashboard
           return new LoginResult("donor", donor);
       }
       
       Receiver receiver = receiverdao.getReceiverByPhone(username);
       
       if(receiver != null && PasswordUtil.checkPassword(inputPassword,receiver.getPassword()))
       {
           //open receiver dashboard
           return new LoginResult("receiver", receiver);
       }
       
        return new LoginResult("invalid", null);
    
    
    }
}