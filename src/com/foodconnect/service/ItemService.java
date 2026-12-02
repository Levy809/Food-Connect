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

import com.foodconnect.dao.ItemDAO;
import com.foodconnect.model.Item;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ItemService {
    ItemDAO itemDao = new ItemDAO();
    
     public ItemService() {
        // NO Item creation here
    }
     
    //Checking if expired
    public boolean isExpired(Item item) {
        return item.getExpiryDate().isAfter(LocalDate.now());
    }
    
    //Return only Fresh Items
    public List<Item> getFreshItemsByDonation(int donationId) {
        List<Item> items  = itemDao.getItemByDonationId(donationId);
        List<Item> freshItems = new ArrayList<>();
        
        for(Item itemObj : items ) {
            if(!isExpired(itemObj)){
                freshItems.add(itemObj);
            }        
        }
        return freshItems;
    }
    
    //Count fresh items
    public int countFreshItems() {
        List<Item> items = itemDao.getAllItems();
        int count = 0;
        LocalDate today = LocalDate.now();
        
        for(Item item: items) {
            if(item.getExpiryDate().isAfter(today.plusDays(5))) {
                count++;
            }
        }
        return count;
    }
    
    //Count nearly expired items
    public int countNearlyExpiredItems() {
        List<Item> items = itemDao.getAllItems();
        int count = 0;
        LocalDate today = LocalDate.now();
        
        for(Item item: items) {
            if(item.getExpiryDate().isBefore(today.plusDays(5)) && item.getExpiryDate().isAfter(today)) {
                count++;
            }
        }
        return count;
    }
    
    //Basic CRUD operations of the items
    
    //Add items 
    public boolean addItem(Item item) {
        
        if(item.getQuantity() <= 0 ) return false; //No quantity
        if(!item.getExpiryDate().isAfter(LocalDate.now())) return false; //Already Expired only tomorrow ok
        
        return itemDao.insertItem(item);
    }
    
    //Update item
    public boolean updateItem(Item item) {
        return itemDao.updateItem(item);
    }
    
    //delete item
    public boolean deleteItem(int itemId) {
        return itemDao.deleteItem(itemId);
    }
    
    //View Items of a donation
    public List<Item> getItemByDonationId(int donationId) {
        return itemDao.getItemByDonationId(donationId);
    }
    
    public boolean canDeleteItem(int itemId){
        return itemDao.canDeleteItem(itemId);
    }
}
