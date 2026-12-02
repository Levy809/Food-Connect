/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class to manage database connections for the Food Connect project.
 * This class provides a single method to get a connection to the MySQL database.
 */

public class DBConnection {
    
    //Static variable to hold the connection
    static Connection con = null;

    /**
     * Returns a connection to the MySqL Database
     * @return
     */
    public static Connection getConnection() {
        try {
            //Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            //Database url, username, password
            String url = "jdbc:mysql://localhost:3306/foodconnectdb";
            String user = "root";
            String pass = "";
            
            //Establish Connection
            con = DriverManager.getConnection(url, user, pass);
        }
        
        catch (ClassNotFoundException | SQLException e) {
            System.out.print(e);
        }
        
        //If successful then returns connection object else returns null which was initialized previously
        return con;
    }   
}
