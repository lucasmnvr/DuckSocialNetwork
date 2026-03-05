package com.ducktaskrunner.UserInterface;

import Service.ServiceComunitati;
import Service.ServiceEvent;
import Service.ServiceFriendship;
import Service.ServiceUser;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application
{
    private static ServiceUser service;
    private static ServiceFriendship serviceFriendship;
    private static ServiceComunitati serviceComunitati;
    private static ServiceEvent serviceEvent;
    public static void setService(ServiceUser s, ServiceFriendship sf, ServiceComunitati sc, ServiceEvent se)
    {
        service=s;
        serviceFriendship=sf;
        serviceComunitati=sc;
        serviceEvent=se;
    }
    @Override
    public void start(Stage stage)
    {
        try
        {
            var url = MainApp.class.getResource("/gui.fxml");
            if (url == null) {
                System.err.println("[ERROR] FXML '/gui.fxml' not found on classpath. Ensure src/resources is marked as Resources Root and included in the runtime classpath.");
                throw new IOException("FXML '/gui.fxml' not found on classpath");
            }
            FXMLLoader loader=new FXMLLoader(url);
            Scene scene=new Scene(loader.load(),900,400);
            GuiController controller=loader.getController();
            controller.setService(service,serviceFriendship,serviceComunitati,serviceEvent);
            stage.setTitle("Duck Social Network");
            stage.setScene(scene);
            stage.show();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }
    public static void main(String[] args)
    {
        launch(args);
    }
}
