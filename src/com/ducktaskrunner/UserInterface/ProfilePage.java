package com.ducktaskrunner.UserInterface;

import Domain.Duck;
import Domain.Persoana;
import Domain.User;
import Service.ServiceFriendship;
import Service.ServiceUser;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.lang.reflect.Method;
import java.util.List;

public class ProfilePage implements Page
{
    private final User user;
    private final ServiceFriendship serviceFriendship;
    private final ServiceUser serviceUser;

    public ProfilePage(User user,ServiceFriendship serviceFriendship,ServiceUser serviceUser)
    {
        this.user=user;
        this.serviceFriendship=serviceFriendship;
        this.serviceUser=serviceUser;
    }

    @Override
    public void show(Stage owner)
    {
        Stage stage=new Stage();
        stage.setTitle("Profil - " + safe(user==null ? null : user.getUsername()));
        if (owner!=null)
        {
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
        }
        Circle avatar=new Circle(42);
        avatar.setStyle("-fx-fill: #d9d9d9; -fx-stroke: #b0b0b0; -fx-stroke-width: 1;");
        Label usernameBig=new Label(safe(user.getUsername()));
        usernameBig.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        int friendsCount=0;
        if (serviceFriendship!=null)
        {
            List<String> friends=serviceFriendship.service_getFriendsOfUser(user.getUsername());
            if (friends!=null) friendsCount=friends.size();
        }

        int inboxCount=0;
        if (serviceUser!=null)
        {
            var inbox=serviceUser.service_get_inbox(user);
            if (inbox!=null) inboxCount=inbox.size();
        }

        VBox statsBox=new VBox(8,
                statRow("Prieteni",String.valueOf(friendsCount)),
                statRow("Inbox",String.valueOf(inboxCount))
        );
        statsBox.setPadding(new Insets(10));
        statsBox.setStyle("-fx-background-color: #f6f6f6; -fx-background-radius: 10;");

        VBox left=new VBox(14,avatar,usernameBig,new Separator(), statsBox);
        left.setAlignment(Pos.TOP_CENTER);
        left.setPadding(new Insets(10));
        left.setPrefWidth(220);

        Label detailsTitle = new Label("Detalii utilizator");
        detailsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox details = new VBox(10);
        details.getChildren().add(detailsTitle);
        details.getChildren().add(new Separator());

        details.getChildren().add(detailRow("Username", safe(user.getUsername())));
        details.getChildren().add(detailRow("Email", safe(user.getEmail())));
        details.getChildren().add(detailRow("Tip cont", user.getClass().getSimpleName()));
        details.getChildren().add(new Separator());

        if (user instanceof Persoana p)
        {
            details.getChildren().add(detailRow("Nume", safe(p.getNume())));
            details.getChildren().add(detailRow("Prenume", safe(p.getPrenume())));
            details.getChildren().add(detailRow("Data nasterii", safe(p.getDataNasterii())));
            details.getChildren().add(detailRow("Ocupatie", safe(p.getOcupatie())));
            details.getChildren().add(detailRow("Nivel empatie", String.valueOf(p.getNivelEmpatie())));
        }
        else if (user instanceof Duck d)
        {

            details.getChildren().add(detailRow("Tip rata", safe(d.getTip().name())));
            details.getChildren().add(detailRow("Viteza", safe(String.valueOf(d.getViteza()))));
            details.getChildren().add(detailRow("Rezistenta", safe(String.valueOf(d.getRezistenta()))));
        }
        else
        {
            details.getChildren().add(new Label("Detalii specifice indisponibile pentru acest tip de user."));
        }

        VBox right = new VBox(12, details);
        right.setPadding(new Insets(16));
        VBox.setVgrow(details, Priority.ALWAYS);

        Button close = new Button("Inchide");
        close.setOnAction(e -> stage.close());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom = new HBox(10, spacer, close);
        bottom.setPadding(new Insets(0, 16, 16, 16));
        bottom.setAlignment(Pos.CENTER_RIGHT);

        BorderPane root = new BorderPane();
        root.setLeft(left);
        root.setCenter(right);
        root.setBottom(bottom);
        stage.setScene(new Scene(root, 720, 420));
        stage.show();
    }

    private HBox statRow(String name, String value)
    {
        Label l = new Label(name + ":");
        l.setStyle("-fx-text-fill: #444;");
        Label v = new Label(safe(value));
        v.setStyle("-fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(8, l, spacer, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private HBox detailRow(String label, String value)
    {
        Label l = new Label(label + ":");
        l.setMinWidth(140);
        l.setStyle("-fx-text-fill: #333;");
        Label v = new Label(safe(value));
        v.setWrapText(true);
        HBox row = new HBox(10, l, v);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private String safe(String s)
    {
        return s==null ? "" : s;
    }
}
