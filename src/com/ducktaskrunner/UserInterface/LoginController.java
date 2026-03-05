package com.ducktaskrunner.UserInterface;

import Domain.*;
import Service.AsyncEventService;
import Service.ServiceEvent;
import Service.ServiceFriendship;
import Service.ServiceUser;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.KeyFrame;
import javafx.animation.Animation;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class LoginController
{
    private ServiceUser serviceUser;
    private ServiceFriendship serviceFriendship;
    private ServiceEvent serviceEvent;
    private AsyncEventService asyncEventService;
    private User user;
    private Timeline inboxTimeline;
    private Message selectedReplyTarget;

    @FXML
    Label welcomeLabel;
    @FXML
    Button btnAddFriend;
    @FXML
    Button btnDelFriend;
    @FXML
    Button btnViewFriends;
    @FXML
    Button btnInbox;
    @FXML
    Button btnDM;
    @FXML
    Button btnRaceEvent;
    @FXML
    Button btnSubscribeEvent;
    @FXML
    Button btnManageEvents;
    @FXML
    Button btnViewProfile;

    public void setService(ServiceUser s, ServiceFriendship sf, ServiceEvent se, User u)
    {
        serviceUser=s;
        serviceFriendship=sf;
        user=u;
        welcomeLabel.setText("Bine ai venit "+user.getUsername());
        updateInboxFlicker();
        serviceEvent = se;
        if (se==null) asyncEventService=null;
        else asyncEventService=new AsyncEventService(se);
        boolean canAdmin=(u instanceof Persoana);
        btnManageEvents.setDisable(!canAdmin);
    }
    public void dispose()
    {
        if (asyncEventService!=null) asyncEventService.close();
    }

    public void initialize()
    {
        btnDM.setOnAction(e->MessagesAction());
        btnInbox.setOnAction(e->InboxAction());
        btnAddFriend.setOnAction(e->AddFriendAction());
        btnViewFriends.setOnAction(e->ViewFriendsAction());
        btnRaceEvent.setOnAction(e->RaceEventAction());
        btnSubscribeEvent.setOnAction(e->SubscribeEventAction());
        btnManageEvents.setOnAction(e->ManageEventsAction());
        btnViewProfile.setOnAction(e->ViewProfileAction());
    }

    private void reloadConversation(String myUsername, String friendUsername, ListView<Message> conversationList)
    {
        if (serviceUser == null || myUsername == null || friendUsername == null)
        {
            conversationList.setItems(FXCollections.observableArrayList());
            return;
        }

        List<Message> messages = serviceUser.service_getConversation(myUsername, friendUsername);
        if (messages == null)
        {
            conversationList.setItems(FXCollections.observableArrayList());
            return;
        }

        conversationList.setItems(FXCollections.observableArrayList(messages));
    }

    public void MessagesAction()
    {
        if (user == null || serviceUser == null || serviceFriendship == null) return;

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Conversatii");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        ComboBox<String> friendsCombo = new ComboBox<>();
        ListView<Message> conversationList = new ListView<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        conversationList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Message m, boolean empty) {
                super.updateItem(m,empty);
                if (empty || m==null)
                {
                    setText(null);
                    return;
                }
                String sender=m.get_sender();
                String label="";
                if (sender.equals(user.getUsername())) label="Me";
                else label=sender;
                String timeText="";
                if (m.getTimestamp()!=null) timeText=m.getTimestamp().format(formatter);
                String replyHint="";
                if (m.getReply()!=null)
                {
                    replyHint=" (reply to: " + m.getReply().getContent() + ")";
                }
                setText("[" + timeText + "] " + label + replyHint + ": " + m.getContent());
            }
        });

        Label replyLabel = new Label();
        replyLabel.setVisible(false);
        Button cancelReplyButton = new Button("Cancel reply");
        cancelReplyButton.setVisible(false);

        cancelReplyButton.setOnAction(e -> {
            selectedReplyTarget = null;
            replyLabel.setText("");
            replyLabel.setVisible(false);
            cancelReplyButton.setVisible(false);
            conversationList.getSelectionModel().clearSelection();
        });

        conversationList.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            selectedReplyTarget = newSel;
            if (newSel == null)
            {
                replyLabel.setText("");
                replyLabel.setVisible(false);
                cancelReplyButton.setVisible(false);
                return;
            }
            String preview = newSel.getContent();
            if (preview == null) preview = "";
            if (preview.length() > 60) preview = preview.substring(0, 60) + "...";

            replyLabel.setText("Replying to: " + newSel.get_sender() + " — " + preview);
            replyLabel.setVisible(true);
            cancelReplyButton.setVisible(true);
        });

        TextField messageField = new TextField();
        messageField.setPromptText("Scrie un mesaj...");
        Button sendButton = new Button("Send");

        HBox replyBox = new HBox(10, replyLabel, cancelReplyButton);
        HBox inputBox = new HBox(5, messageField, sendButton);
        HBox.setHgrow(messageField, Priority.ALWAYS);

        VBox leftBox = new VBox(10, new Label("Prieteni"), friendsCombo);
        VBox rightBox = new VBox(10, new Label("Conversatie"), conversationList, replyBox, inputBox);
        VBox.setVgrow(conversationList, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setLeft(leftBox);
        root.setCenter(rightBox);
        dialog.getDialogPane().setContent(root);

        List<String> friends = serviceFriendship.service_getFriendsOfUser(user.getUsername());
        friendsCombo.setItems(FXCollections.observableArrayList(friends));

        friendsCombo.setOnAction(e -> {
            String friend = friendsCombo.getSelectionModel().getSelectedItem();
            selectedReplyTarget=null;
            replyLabel.setText("");
            replyLabel.setVisible(false);
            cancelReplyButton.setVisible(false);
            if (friend == null)
            {
                conversationList.setItems(FXCollections.observableArrayList());
                return;
            }
            reloadConversation(user.getUsername(), friend, conversationList);
        });

        sendButton.setOnAction(e -> {
            String friend = friendsCombo.getSelectionModel().getSelectedItem();
            if (friend == null) return;
            String text = messageField.getText();
            if (text == null) text = "";
            text = text.trim();
            if (text.isEmpty()) return;

            if (selectedReplyTarget==null)
            {
                serviceUser.service_sendMessage(user.getUsername(), friend, text);
            }
            else
            {
                serviceUser.service_sendReply(user.getUsername(),friend,text,selectedReplyTarget.getId());
            }

            messageField.clear();
            selectedReplyTarget=null;
            replyLabel.setText("");
            replyLabel.setVisible(false);
            cancelReplyButton.setVisible(false);
            conversationList.getSelectionModel().clearSelection();
            reloadConversation(user.getUsername(), friend, conversationList);
        });

        if (!friends.isEmpty())
        {
            friendsCombo.getSelectionModel().selectFirst();
            String firstFriend = friendsCombo.getSelectionModel().getSelectedItem();
            reloadConversation(user.getUsername(), firstFriend, conversationList);
        }
        dialog.showAndWait();
    }

    public void InboxAction()
    {
        if (user==null || serviceUser==null || serviceFriendship==null) return;
        Dialog<ButtonType> dialog=new Dialog<>();
        dialog.setTitle("Inbox");

        ButtonType acceptType=new ButtonType("Accept",ButtonBar.ButtonData.OK_DONE);
        ButtonType rejectType=new ButtonType("Reject",ButtonBar.ButtonData.NO);
        ButtonType markReadType=new ButtonType("Mark as read",ButtonBar.ButtonData.APPLY);
        ButtonType closeType=ButtonType.CLOSE;
        dialog.getDialogPane().getButtonTypes().addAll(acceptType,rejectType,markReadType,closeType);

        List<Object> notifications=serviceUser.service_get_inbox(user);
        ListView<Object> listView=new ListView<>();
        listView.setItems(FXCollections.observableArrayList(notifications));

        listView.setCellFactory(lv -> new ListCell<Object>() {
            @Override
            protected void updateItem(Object obj, boolean empty) {
                super.updateItem(obj, empty);
                if (empty || obj == null)
                {
                    setText(null);
                    return;
                }
                if (obj instanceof FriendRequest item)
                {
                    String fromName = item.get_sender();
                    String message  = item.getContent();
                    setText("From: " + fromName + " | Status: " + item.getStatus() + " | " + message);
                }
                else if (obj instanceof Notification item)
                {
                    String fromName = item.getFrom();
                    String message  = item.getMessage();
                    setText("From: " + fromName + " | Read: " + item.isSeen() + " | " + message);
                }
                else
                {
                    setText(String.valueOf(obj));
                }
            }
        });

        dialog.getDialogPane().setContent(listView);
        Button acceptButton=(Button) dialog.getDialogPane().lookupButton(acceptType);
        Button rejectButton=(Button) dialog.getDialogPane().lookupButton(rejectType);
        Button markReadButton=(Button) dialog.getDialogPane().lookupButton(markReadType);
        acceptButton.setDisable(true);
        rejectButton.setDisable(true);
        markReadButton.setDisable(true);

        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            boolean isFriendRequest=newSel instanceof FriendRequest;
            boolean canMarkRead=(newSel instanceof Notification n) && !n.isSeen();
            acceptButton.setDisable(!isFriendRequest);
            rejectButton.setDisable(!isFriendRequest);
            markReadButton.setDisable(!canMarkRead);
        });

        dialog.setResultConverter(buttonType -> buttonType);
        dialog.showAndWait().ifPresent(buttonType -> {
            Object selObj=listView.getSelectionModel().getSelectedItem();
            if (buttonType==acceptType || buttonType==rejectType)
            {
                if (!(selObj instanceof FriendRequest selected)) return;
                if (buttonType == acceptType)
                {
                    String fromUser = selected.get_sender();
                    serviceFriendship.service_add_friendship(user.getUsername(), fromUser);
                    selected.setStatus("approved");
                    serviceUser.service_change_requestStatus(fromUser, user.getUsername(), "approved");
                }
                else if (buttonType == rejectType)
                {
                    String fromUser = selected.get_sender();
                    selected.setStatus("rejected");
                    serviceUser.service_change_requestStatus(fromUser, user.getUsername(), "rejected");
                }
                listView.refresh();
                updateInboxFlicker();
                return;
            }
            if (buttonType==markReadType)
            {
                if (!(selObj instanceof Notification n)) return;
                if (n.isSeen()) return;

                serviceUser.service_change_notificationStatus(n.getFrom(), user.getUsername(), true);

                n.setSeen(true);
                listView.refresh();
                updateInboxFlicker();
            }
        });
    }

    public void AddFriendAction()
    {
        if (user==null || serviceUser==null || serviceFriendship==null) return;
        Dialog dialog=new Dialog();
        dialog.setTitle("Adauga Prieteni");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        TextField usernameField=new TextField();
        usernameField.setPromptText("Username prieten");
        dialog.getDialogPane().setContent(usernameField);

        dialog.showAndWait();
        serviceFriendship.service_add_request(user.getUsername(),usernameField.getText());
    }

    public void ViewFriendsAction()
    {
        if (user==null || serviceUser==null || serviceFriendship==null) return;

        Dialog dialog=new Dialog();
        dialog.setTitle("Prieteni");
        dialog.setHeaderText("Prieteni");
        dialog.setContentText(serviceFriendship.service_getFriendsOfUser(user.getUsername()).toString());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void startInboxFlicker()
    {
        if (btnInbox==null) return;
        if (inboxTimeline==null)
        {
            inboxTimeline=new Timeline(
                    new KeyFrame(Duration.ZERO, e -> btnInbox.setStyle("-fx-background-color: #ffcc00;")),
                    new KeyFrame(Duration.millis(350), e -> btnInbox.setStyle("")),
                    new KeyFrame(Duration.millis(700), e -> btnInbox.setStyle("-fx-background-color: #ffcc00;"))
            );
            inboxTimeline.setCycleCount(Animation.INDEFINITE);
            if (inboxTimeline.getStatus()!=Animation.Status.RUNNING) inboxTimeline.playFromStart();
        }
    }

    private void stopInboxFlicker()
    {
        if (btnInbox==null) return;
        if (inboxTimeline!=null) inboxTimeline.stop();
        btnInbox.setStyle("");
    }

    private void updateInboxFlicker()
    {
        if (user == null || serviceUser == null) return;
        List<Object> requests = serviceUser.service_get_inbox(user);
        if (requests != null && !requests.isEmpty()) startInboxFlicker();
        else stopInboxFlicker();
    }

    private Throwable rootCause(Throwable ex)
    {
        if (ex instanceof CompletionException ce && ce.getCause() != null) return ce.getCause();
        return ex;
    }

    private void RaceEventAction()
    {
        if (user==null || asyncEventService==null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Race Event (async)");
        ButtonType runType = new ButtonType("Run", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(runType, ButtonType.CANCEL);

        TextField eventNameField = new TextField();
        eventNameField.setPromptText("Nume eveniment");

        TextField messageField = new TextField();
        messageField.setPromptText("Mesaj catre abonati");

        VBox box = new VBox(10, eventNameField, messageField);
        dialog.getDialogPane().setContent(box);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != runType) return;

            String eventName;
            if (eventNameField.getText() == null) eventName = "";
            else eventName = eventNameField.getText().trim();
            String msg;
            if (messageField.getText() == null) msg = "";
            else msg = messageField.getText().trim();
            if (eventName.isEmpty()) return;
            if (msg.isEmpty()) msg = "Race started!";
            final String msg2=msg;

            btnRaceEvent.setDisable(true);

            asyncEventService
                    .addEventAsync("RaceEvent", eventName)
                    .thenCompose(v -> asyncEventService.subscribeAsync(eventName, user.getUsername()))
                    .thenCompose(v -> asyncEventService.notifySubscribersAsync(eventName, msg2))
                    .thenCompose(v -> asyncEventService.startEventAsync(eventName, Map.of("user", user.getUsername())))
                    .whenComplete((v, ex) -> Platform.runLater(() -> {
                        btnRaceEvent.setDisable(false);

                        if (ex != null)
                        {
                            Throwable rootCause = rootCause(ex);
                            rootCause.printStackTrace();
                            Alert a = new Alert(Alert.AlertType.ERROR);
                            a.setTitle("Race Event");
                            a.setHeaderText("Eroare la rularea RaceEvent");
                            a.setContentText(rootCause.getMessage()==null ? "" : (": "+ rootCause.getMessage()));
                            a.showAndWait();
                        }
                        else
                        {
                            Alert a = new Alert(Alert.AlertType.INFORMATION);
                            a.setTitle("Race Event");
                            a.setHeaderText("RaceEvent rulat cu succes");
                            a.setContentText("Event: " + eventName);
                            a.showAndWait();
                        }
                    }));
        });
    }

    private void SubscribeEventAction()
    {
        if (user == null || asyncEventService == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Subscribe / Unsubscribe event");

        ButtonType subscribeType = new ButtonType("Subscribe", ButtonBar.ButtonData.OK_DONE);
        ButtonType unsubscribeType = new ButtonType("Unsubscribe", ButtonBar.ButtonData.APPLY);
        dialog.getDialogPane().getButtonTypes().addAll(subscribeType, unsubscribeType, ButtonType.CANCEL);

        TextField eventNameField = new TextField();
        eventNameField.setPromptText("Nume eveniment");

        dialog.getDialogPane().setContent(new VBox(10, eventNameField));

        dialog.showAndWait().ifPresent(bt -> {
            String eventName;
            if (eventNameField.getText() != null) eventName = eventNameField.getText().trim();
            else
            {
                eventName = "";
            }
            if (eventName.isEmpty()) return;

            CompletableFuture<Void> task;
            if (bt == subscribeType)
            {
                task = asyncEventService.subscribeAsync(eventName, user.getUsername());
            }
            else if (bt == unsubscribeType)
            {
                task = asyncEventService.unsubscribeAsync(eventName, user.getUsername());
            }
            else return;

            btnSubscribeEvent.setDisable(true);

            task.whenComplete((v, ex) -> Platform.runLater(() -> {
                btnSubscribeEvent.setDisable(false);
                if (ex != null)
                {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("Event");
                    a.setHeaderText("Operatie esuata");
                    a.setContentText(ex.getMessage());
                    a.showAndWait();
                }
                else
                {
                    Alert a = new Alert(Alert.AlertType.INFORMATION);
                    a.setTitle("Event");
                    a.setHeaderText("Operatie reusita");
                    a.setContentText("Event: " + eventName);
                    a.showAndWait();
                }
            }));
        });
    }

    private void ManageEventsAction()
    {
        if (user == null || asyncEventService == null) return;
        if (!(user instanceof Persoana)) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Admin events");

        ButtonType createType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        ButtonType notifyType = new ButtonType("Notify subscribers", ButtonBar.ButtonData.APPLY);
        ButtonType startType  = new ButtonType("Start event", ButtonBar.ButtonData.YES);
        ButtonType deleteType = new ButtonType("Delete", ButtonBar.ButtonData.NO);
        dialog.getDialogPane().getButtonTypes().addAll(createType, notifyType, startType, deleteType, ButtonType.CANCEL);

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Event", "RaceEvent");
        typeBox.getSelectionModel().selectFirst();

        TextField eventNameField = new TextField();
        eventNameField.setPromptText("Nume eveniment");

        TextField messageField = new TextField();
        messageField.setPromptText("Mesaj");

        dialog.getDialogPane().setContent(new VBox(10, typeBox, eventNameField, messageField));

        dialog.showAndWait().ifPresent(bt -> {
            String eventName;
            if (eventNameField.getText() != null) eventName = eventNameField.getText().trim();
            else
            {
                eventName = "";
            }
            if (eventName.isEmpty()) return;
            CompletableFuture<Void> task = null;

            if (bt == createType)
            {
                String type = typeBox.getValue();
                task = asyncEventService.addEventAsync(type, eventName);
            }
            else if (bt == notifyType)
            {
                String msg="";
                if (messageField.getText() != null) msg = messageField.getText().trim();
                if (!msg.isEmpty()) task = asyncEventService.notifySubscribersAsync(eventName, msg);
            }
            else if (bt == startType)
            {
                task = asyncEventService.startEventAsync(eventName, Map.of("admin", user.getUsername()));
            }
            else if (bt == deleteType)
            {
                task = asyncEventService.deleteEventAsync(eventName);
            }
            else return;

            btnManageEvents.setDisable(true);

            task.whenComplete((v, ex) -> Platform.runLater(() -> {
                btnManageEvents.setDisable(false);

                if (ex != null)
                {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("Admin events");
                    a.setHeaderText("Operatie esuata");
                    a.setContentText(ex.getMessage());
                    a.showAndWait();
                }
                else
                {
                    Alert a = new Alert(Alert.AlertType.INFORMATION);
                    a.setTitle("Admin events");
                    a.setHeaderText("Operatie reusita");
                    a.setContentText("Event: " + eventName);
                    a.showAndWait();
                }
            }));
        });
    }

    private void ViewProfileAction()
    {
        if (user==null || serviceUser==null) return;
        Stage owner=null;
        if (welcomeLabel!=null && welcomeLabel.getScene()!=null && welcomeLabel.getScene().getWindow() instanceof Stage s)
        {
            owner=s;
        }
        Page profilePage=new ProfilePage(user,serviceFriendship,serviceUser);
        profilePage.show(owner);
    }
}