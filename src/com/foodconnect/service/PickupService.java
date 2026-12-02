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
import com.foodconnect.dao.PickupDAO;
import com.foodconnect.model.Pickup;
import java.time.LocalDateTime;
import java.util.List;
public class PickupService {
    
    PickupDAO pickupdao = new PickupDAO();
    
    //Total Pickup for I don't know what but I think I saw it in the dashboard of receiver?
    public int totalPickup() {
        return pickupdao.getTotalPickup();
    }
    
    //schedule pickup
    public boolean schedulePickup(Pickup pickup){
        return pickupdao.insertPickup(pickup);
    
    
    }
    //View Pickup by receiver
    public List<Pickup> getPickupByReceiver(int receiverId){
        return pickupdao.getPickupsByReceiver(receiverId);
    }
    
    //view Pickup by donor 
    public List<Pickup> getPickupByDonor(int donorId){
        return pickupdao.getPickupsByDonor(donorId);
    }
    
}
