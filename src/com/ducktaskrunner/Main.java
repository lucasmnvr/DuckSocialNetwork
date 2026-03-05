package com.ducktaskrunner;

import com.ducktaskrunner.UserInterface.UI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class  Main
{
    public static void main(String[] args)
    {
        try(Connection conn= DriverManager.getConnection("jdbc:postgresql://localhost:5432/DuckSocialNetwork","postgres","pesteverde05"))
        {
            System.out.println("Connected to database");
            UI ui=new UI(conn);
            ui.run();
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
    }
}