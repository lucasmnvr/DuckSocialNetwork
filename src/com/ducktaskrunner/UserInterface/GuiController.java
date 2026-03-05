package com.ducktaskrunner.UserInterface;

import Domain.Duck;
import Domain.DuckType;
import Domain.User;
import Service.ServiceComunitati;
import Service.ServiceEvent;
import Service.ServiceFriendship;
import Service.ServiceUser;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GuiController
{
    private ServiceUser serviceUser;
    private ServiceFriendship serviceFriendship;
    private ServiceComunitati serviceComunitati;
    private ServiceEvent serviceEvent;

    private static final int PAGE_SIZE=5;
    private int currentPage=0;

    @FXML
    TableView<Duck> tableDuck;
    @FXML
    ComboBox<Object> comboBox;
    @FXML
    Button btnAddUser;
    @FXML
    Button btnDelUser;
    @FXML
    Button btnAddFriend;
    @FXML
    Button btnDelFriend;
    @FXML
    Button btnStats;
    @FXML
    Button btnNext;
    @FXML
    Button btnBack;
    @FXML
    Button btnLogin;
    @FXML
    TableColumn<Duck,String> columnUsername;
    @FXML
    TableColumn<Duck,String> columnEmail;
    @FXML
    TableColumn<Duck,String> columnTip;
    @FXML
    TableColumn<Duck,Double> columnViteza;
    @FXML
    TableColumn<Duck,Double> columnRezistenta;
    @FXML
    TableColumn<Duck,Integer> columnIdCard;
    public void setService(ServiceUser s,ServiceFriendship sf,ServiceComunitati sc,ServiceEvent se)
    {
        serviceUser=s;
        serviceFriendship=sf;
        serviceComunitati=sc;
        serviceEvent=se;
        loadDucks();
    }
    public void initialize()
    {
        tableDuck.setFixedCellSize(25);
        tableDuck.setPrefHeight(25*5+30);
        columnUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        columnEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        columnTip.setCellValueFactory(new PropertyValueFactory<>("tip"));
        columnViteza.setCellValueFactory(new PropertyValueFactory<>("viteza"));
        columnRezistenta.setCellValueFactory(new PropertyValueFactory<>("rezistenta"));
        columnIdCard.setCellValueFactory(new PropertyValueFactory<>("idCard"));
        comboBox.getItems().add("Toate");
        comboBox.getItems().addAll(DuckType.values());
        comboBox.getSelectionModel().selectFirst();

        comboBox.setOnAction(e->{
            currentPage=0;
            reloadData();
        });

        btnAddUser.setOnAction(e->addUserAction(tableDuck));
        btnDelUser.setOnAction(e->deleteUserAction());
        btnAddFriend.setOnAction(e->addFriendAction());
        btnDelFriend.setOnAction(e->deleteFriendAction());
        btnStats.setOnAction(e->statsAction());
        btnNext.setOnAction(e->nextAction());
        btnBack.setOnAction(e->backAction());
        btnLogin.setOnAction(e->loginAction());
    }
    public void loadDucks()
    {
        currentPage=0;
        reloadData();
    }

    private void reloadData()
    {
        updatePage();
    }
    private void updatePage()
    {
        if (serviceUser==null)
        {
            tableDuck.setItems(FXCollections.observableArrayList());
            btnBack.setDisable(true);
            btnNext.setDisable(true);
            return;
        }

        Object selection=comboBox.getSelectionModel().getSelectedItem();
        int totalItems;
        int totalPages;
        if (selection==null || selection.equals("Toate")) totalItems=serviceUser.service_countDucks();
        else totalItems=serviceUser.service_countDucksByType((DuckType)selection);
        if (totalItems==0) totalPages=1;
        else totalPages=(int) Math.ceil((double)totalItems/PAGE_SIZE);
        if (currentPage<0) currentPage=0;
        if (currentPage>=totalPages) currentPage=totalPages-1;

        int offset=currentPage*PAGE_SIZE;
        List<Duck> pageItems;
        if (selection==null || selection.equals("Toate")) pageItems=serviceUser.service_get_ducks(PAGE_SIZE,offset);
        else pageItems=serviceUser.service_getDucksByType((DuckType)selection,PAGE_SIZE,offset);

        if (pageItems==null) pageItems=java.util.List.of();

        tableDuck.setItems(FXCollections.observableArrayList(pageItems));
        btnBack.setDisable(currentPage==0);
        btnNext.setDisable(currentPage>=totalPages-1);
    }
    private void nextAction()
    {
        currentPage++;
        if (currentPage<0) currentPage=0;
        updatePage();
    }
    private void backAction()
    {
        if (currentPage>0) currentPage--;
        updatePage();
    }
    private void addUserAction(TableView<Duck> table)
    {
        Dialog<User> dialog=new Dialog<>();
        dialog.setTitle("Adauga utilizator");
        dialog.setHeaderText("Introduceti datele utilizatorului");
        ButtonType btnTypeOk=new ButtonType("OK",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnTypeOk,ButtonType.CANCEL);

        GridPane grid=new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20,150,10,10));
        TextField usernameField=new TextField();
        usernameField.setPromptText("Username");
        TextField emailField=new TextField();
        emailField.setPromptText("Email");
        TextField passwordField=new TextField();
        passwordField.setPromptText("Password");

        ComboBox<String> typeSelector = new ComboBox<>();
        typeSelector.getItems().addAll("Persoana","Rata");
        typeSelector.setValue("Persoana");

        TextField nume=new TextField();
        nume.setPromptText("Nume");
        TextField prenume=new TextField();
        prenume.setPromptText("Prenume");
        TextField dataNasterii=new TextField();
        dataNasterii.setPromptText("Data nasterii");
        TextField ocupatie=new TextField();
        ocupatie.setPromptText("Ocupatie");
        TextField nivelEmpatie=new TextField();
        nivelEmpatie.setPromptText("Nivel empatie");
        VBox personFields=new VBox(5, new Label("Nume:"),nume,new Label("Prenume"),prenume,new Label("Data nasterii:"),dataNasterii,new Label("Ocupatie:"),ocupatie,new Label("Nivel empatie:"),nivelEmpatie);

        ComboBox<DuckType> duckTypeSelector = new ComboBox<>();
        duckTypeSelector.getItems().addAll(DuckType.values());
        TextField viteza=new TextField();
        viteza.setPromptText("Viteza");
        TextField rezistenta=new TextField();
        rezistenta.setPromptText("Rezistenta");
        VBox duckFields=new VBox(5, new Label("Tip Rata:"),duckTypeSelector,new Label("Viteza:"),viteza,new Label("Rezistenta:"),rezistenta);
        duckFields.setVisible(false);

        grid.add(new Label("Tip utilizator:"),0,0);
        grid.add(typeSelector,1,0);
        grid.add(new Label("Utilizator:"),0,1);
        grid.add(usernameField,1,1);
        grid.add(new Label("Email:"),0,2);
        grid.add(emailField,1,2);
        grid.add(new Label("Parola:"),0,3);
        grid.add(passwordField,1,3);
        grid.add(personFields,1,4);
        grid.add(duckFields,1,4);

        typeSelector.setOnAction(e->{
            if (typeSelector.getValue().equals("Persoana"))
            {
                personFields.setVisible(true);
                personFields.setManaged(true);
                duckFields.setVisible(false);
                duckFields.setManaged(false);
            }
            else
            {
                personFields.setVisible(false);
                personFields.setManaged(false);
                duckFields.setVisible(true);
                duckFields.setManaged(true);
            }
        });

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(dialogButton->{
            if (dialogButton==btnTypeOk)
            {
                Map<String,Object> params=new HashMap<>();
                params.put("username", usernameField.getText());
                params.put("email",emailField.getText());
                params.put("password",passwordField.getText());
                String userType=typeSelector.getValue();
                if (userType.equals("Persoana"))
                {
                    params.put("nume",nume.getText());
                    params.put("prenume",prenume.getText());
                    params.put("dataNasterii",dataNasterii.getText());
                    params.put("ocupatie",ocupatie.getText());
                    params.put("nivelEmpatie",Integer.parseInt(nivelEmpatie.getText()));
                    serviceUser.service_add_user("Persoana",params);
                }
                else
                {
                    params.put("tip",duckTypeSelector.getValue());
                    params.put("viteza",Double.parseDouble(viteza.getText()));
                    params.put("rezistenta",Double.parseDouble(rezistenta.getText()));
                    params.put("id_card",-1);
                    serviceUser.service_add_user("Rata",params);
                }
                return null;
            }
            return null;
        });
        dialog.showAndWait();
        reloadData();
    }
    private void deleteUserAction()
    {
        Dialog<User> dialog=new Dialog<>();
        dialog.setTitle("Sterge utilizator");
        dialog.setHeaderText("Introduceti username-ul");
        ButtonType btnTypeOk=new ButtonType("OK",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnTypeOk,ButtonType.CANCEL);
        TextField usernameField=new TextField();
        usernameField.setPromptText("Username");
        dialog.getDialogPane().setContent(usernameField);
        dialog.showAndWait();
        serviceUser.service_delete_user(usernameField.getText());
        reloadData();
    }
    private void addFriendAction()
    {
        Dialog<User> dialog=new Dialog<>();
        dialog.setTitle("Adauga prietenie");
        dialog.setHeaderText("Introduceti username-urile utilizatorilor");
        ButtonType btnTypeOk=new ButtonType("OK",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnTypeOk,ButtonType.CANCEL);
        TextField username1=new TextField();
        username1.setPromptText("Username1");
        TextField username2=new TextField();
        username2.setPromptText("Username2");
        VBox vbox=new VBox(10,username1,username2);
        dialog.getDialogPane().setContent(vbox);
        dialog.showAndWait();
        serviceFriendship.service_add_friendship(username1.getText(),username2.getText());
    }
    private void deleteFriendAction()
    {
        Dialog<User> dialog=new Dialog<>();
        dialog.setTitle("Sterge prietenie");
        dialog.setHeaderText("Introduceti username-urile utilizatorilor");
        ButtonType btnTypeOk=new ButtonType("OK",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnTypeOk,ButtonType.CANCEL);
        TextField username1=new TextField();
        username1.setPromptText("Username1");
        TextField username2=new TextField();
        username2.setPromptText("Username2");
        VBox vbox=new VBox(10,username1,username2);
        dialog.getDialogPane().setContent(vbox);
        dialog.showAndWait();
        serviceFriendship.service_delete_friendship(username1.getText(),username2.getText());
    }
    private void statsAction()
    {
        int nrComunitati=serviceComunitati.nr_comunitati();
        List<String> sociabila=serviceComunitati.sociabila();
        Alert alert=new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Statistici");
        alert.setHeaderText("Numarul comunitatilor este: "+nrComunitati);
        alert.setContentText("Utilizatorii sociabili sunt: "+sociabila);
        alert.showAndWait();
    }
    private void loginAction()
    {
        Dialog<User> dialog=new Dialog<>();
        dialog.setTitle("Login");
        dialog.setHeaderText("Introduceti username-ul si parola");
        ButtonType btnTypeOk=new ButtonType("OK",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnTypeOk,ButtonType.CANCEL);
        TextField usernameField=new TextField();
        usernameField.setPromptText("Username");
        TextField passwordField=new TextField();
        passwordField.setPromptText("Password");
        VBox vbox=new VBox(10,usernameField,passwordField);
        dialog.getDialogPane().setContent(vbox);
        dialog.showAndWait();
        User user=serviceUser.service_login(usernameField.getText(),passwordField.getText());
        if (user!=null)
        {
            try
            {
                var url = MainApp.class.getResource("/login.fxml");
                FXMLLoader loader = new FXMLLoader(url);
                Scene scene=new Scene(loader.load(),900,400);
                LoginController controller=loader.getController();
                controller.setService(serviceUser,serviceFriendship,serviceEvent,user);
                Stage stage=new Stage();
                stage.setTitle("Duck Social Network");
                stage.setScene(scene);
                stage.show();
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
        }
        else
        {
            Alert alert=new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login failed");
            alert.setHeaderText("Username sau parola incorecte");
            alert.showAndWait();
        }
    }
}
