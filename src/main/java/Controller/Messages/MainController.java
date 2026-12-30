package Controller.Messages;

import Controller.Menu.FriendRequestController;
import Controller.Observers.MVCObserver;
import Controller.Reports.ReportController;
import Domain.Objects.*;
import Domain.Validation.ValidationException;
import Repository.DTO.DTOFriend;
import Repository.Exceptions.RepositoryException;
import Service.FriendshipServices.PageFriendshipService;
import Service.MessageServices.PageMessageService;
import Repository.DTO.DTOMessageSender;
import Service.UserServices.PageUserService;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import util.dto.ServiceDTO;
import util.event.EntityChangeEvent;
import util.event.EntityChangeEventType;
import util.paging.Page;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    @FXML private Label messageStatusLabel;

    @FXML private Label friendNotificationLabel;
    @FXML private Label messageNotificationLabel;
    @FXML private Button unfriendButton;

    @FXML private TableView<DTOMessageSender> chatTable;
    @FXML private TableColumn<DTOMessageSender, Long> messageIdColumn;
    @FXML private TableColumn<DTOMessageSender, String> senderFirstNameColumn;
    @FXML private TableColumn<DTOMessageSender, String> senderLastNameColumn;
    @FXML private TableColumn<DTOMessageSender, String> messageDateColumn;
    @FXML private TableColumn<DTOMessageSender, String> messageColumn;
    @FXML private TableColumn<DTOMessageSender, String> replyToColumn;
    @FXML private Button previousMessageButton;
    @FXML private Button nextMessageButton;
    @FXML private Label messagePageLabel;

    @FXML private TableView<DTOFriend> friendTable;
    @FXML private TableColumn<DTOFriend, Long> friendIdColumn;
    @FXML private TableColumn<DTOFriend, String> friendFirstNameColumn;
    @FXML private TableColumn<DTOFriend, String> friendLastNameColumn;
    @FXML private TableColumn<DTOFriend, String> dateColumn;
    @FXML private Button previousFriendshipButton;
    @FXML private Button nextFriendshipButton;
    @FXML private Label friendshipPageLabel;

    @FXML private TableView<SimpleUser> sendToTable;
    @FXML private TableColumn<SimpleUser,Long> toId;
    @FXML private TableColumn<SimpleUser,String> toFirstNameColumn;
    @FXML private TableColumn<SimpleUser,String> toLastNameColumn;
    @FXML private Button addFriendButton;
    @FXML private Button removeFriendButton;

    @FXML private TextField messageField;
    @FXML private Button sendMessageButton;
    @FXML private Button replyMessageButton;

    private User currentUser = null;
    private PageUserService userService = null;
    private PageFriendshipService friendshipService = null;
    private PageMessageService messageService = null;

    private final MVCObserver<EntityChangeEvent<Friendship>> friendshipObserver = this::updateFriendships;
    private final MVCObserver<EntityChangeEvent<Message>> messageObserver = this::updateMessages;
    private final MVCObserver<EntityChangeEvent<FriendRequest>> friendRequestObserver = this::updateFriendRequests;

    private int pageSize = 0;

    private int friendshipPageNumber = 0;
    private int totalFriendshipNumber = 0;

    private int messagePageNumber = 0;
    private int messageCount = 0;
    private int unseenFriendRequestCount = 0;

    private ServiceDTO serviceBundle = null;

    private final Set<SimpleUser> friendSendList = new HashSet<>();
    private final Set<Long> unseenMessageSet = new HashSet<>();

    public void initServices(ServiceDTO serviceDTO, int pageSize, User currentUser){
        this.serviceBundle = serviceDTO;

        this.userService = serviceDTO.userService();

        this.friendshipService = serviceDTO.friendshipService();
        this.friendshipService.addObserver(friendshipObserver);

        this.messageService = serviceDTO.pageMessageService();
        this.messageService.addObserver(messageObserver);

        this.serviceBundle.friendRequestService().addObserver(friendRequestObserver);

        this.currentUser = currentUser;
        this.pageSize = pageSize;

        simpleUpdateFriendships();
    }
    @FXML
    private void initialize(){
        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("friendId"));
        friendIdColumn.setVisible(false);
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("friendFirstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("friendLastName"));
        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFriendshipDate().format(DATE_FORMAT)));

        messageIdColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        messageIdColumn.setVisible(false);
        senderFirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().senderFirstName()));
        senderLastNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().senderLastName()));
        messageColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().message()));
        messageDateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().date().format(DATE_FORMAT)));
        replyToColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().replyTo()));

        toId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        toId.setVisible(false);
        toFirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFirstName()));
        toLastNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        var friendSelected = friendTable.getSelectionModel().selectedItemProperty().isNull();
        addFriendButton.disableProperty().bind(friendSelected);

        var sendToSelected = sendToTable.getSelectionModel().selectedItemProperty().isNull();
        removeFriendButton.disableProperty().bind(sendToSelected);

        BooleanBinding toListEmpty = Bindings.size(sendToTable.getItems()).isEqualTo(0);
        BooleanBinding messageEmpty = messageField.textProperty().isEmpty();
        BooleanBinding cannotSendMessage = toListEmpty.or(messageEmpty);
        sendMessageButton.disableProperty().bind(cannotSendMessage);

        BooleanBinding messageSelected = chatTable.getSelectionModel().selectedItemProperty().isNull();
        BooleanBinding toListTooMany = Bindings.size(sendToTable.getItems()).greaterThanOrEqualTo(2);
        BooleanBinding cannotReplyMessage = cannotSendMessage.or(messageSelected).or(toListTooMany);
        replyMessageButton.disableProperty().bind(cannotReplyMessage);

        var friendshipSelected = friendTable.getSelectionModel().selectedItemProperty().isNull();

        unfriendButton.disableProperty().bind(friendshipSelected);

        friendTable.getSelectionModel().selectedItemProperty().addListener(c -> simpleUpdateMessages());
    }

    @FXML
    private void onPreviousMessage(ActionEvent event) {
        messagePageNumber -= 1;
        simpleUpdateMessages();
    }

    @FXML
    private void onNextMessage(ActionEvent event) {
        messagePageNumber += 1;
        simpleUpdateMessages();
    }

    @FXML
    private void onPreviousFriendship(ActionEvent event) {
        friendshipPageNumber -= 1;
        simpleUpdateFriendships();
    }

    @FXML
    private void onNextFriendship(ActionEvent event) {
        friendshipPageNumber += 1;
        simpleUpdateFriendships();
    }

    private void simpleUpdateFriendships(){
        Platform.runLater(() -> {
            Page<DTOFriend> page = friendshipService.getUserFriendships(currentUser.getId(), friendshipPageNumber);

            totalFriendshipNumber = page.getTotalNumberOfElements();
            int totalFriendshipPages = Math.max(1, (totalFriendshipNumber + pageSize - 1) / pageSize);

            if(friendshipPageNumber >= totalFriendshipPages){
                friendshipPageNumber = totalFriendshipPages - 1;
            }

            List<DTOFriend> friendships = new ArrayList<>();
            page.getElementsOnPage().forEach(friendships::add);
            friendTable.setItems(FXCollections.observableList(friendships));
            friendTable.refresh();

            previousFriendshipButton.setDisable(friendshipPageNumber <= 0);
            nextFriendshipButton.setDisable(friendshipPageNumber + 1 >= totalFriendshipPages);
            friendshipPageLabel.setText("Page " + (friendshipPageNumber + 1) + " / " + (totalFriendshipPages));
        });
    }

    private void updateFriendships(EntityChangeEvent<Friendship> friendshipEvent){
        if(friendshipEvent.type() == EntityChangeEventType.DELETE){
            Platform.runLater(() -> {
                Friendship deletedFriendship = friendshipEvent.entity();
                if (deletedFriendship.getFriend1().equals(currentUser) || deletedFriendship.getFriend2().equals(currentUser)) {
                    User deletedUser = deletedFriendship.getFriend1();
                    if (deletedUser.getId().equals(currentUser.getId())) {
                        deletedUser = deletedFriendship.getFriend2();
                    }
                    Long deletedFriendId = deletedUser.getId();
                    List<DTOFriend> friends = friendTable.getItems().stream()
                            .filter(friend -> friend.getFriendId().equals(deletedFriendId))
                            .toList();
                    if (!friends.isEmpty()) {
                        simpleUpdateFriendships();
                    }
                }
            });
        }
        else{
            simpleUpdateFriendships();
        }
    }

    private void simpleUpdateMessages(){
        Platform.runLater(() -> {
            DTOFriend currentFriend = friendTable.getSelectionModel().getSelectedItem();
            if (currentFriend != null) {
                Page<DTOMessageSender> page = messageService.showConversation(currentUser.getId(), currentFriend.getFriendId(), messagePageNumber);
                messageCount = page.getTotalNumberOfElements();
                int totalMessagePages = Math.max(1, (messageCount + pageSize - 1) / pageSize);

                List<DTOMessageSender> messageSenders = new ArrayList<>();
                page.getElementsOnPage().forEach(messageSenders::add);
                chatTable.setItems(FXCollections.observableList(messageSenders));
                chatTable.refresh();

                previousMessageButton.setDisable(messagePageNumber <= 0);
                nextMessageButton.setDisable(messagePageNumber + 1 >= totalMessagePages);
                messagePageLabel.setText("Page " + (messagePageNumber + 1) + " / " + (totalMessagePages));
                if (!unseenMessageSet.isEmpty()) {
                    updateUnseenMessages();
                }
            } else {
                chatTable.setItems(FXCollections.observableList(List.of()));
                chatTable.refresh();
            }
        });
    }

    private void updateUnseenMessages(){
        Platform.runLater(() -> {
            chatTable.getItems().forEach(sender -> {
                unseenMessageSet.remove(sender.id());
            });
            messageNotificationLabel.setText("New messages: (" + unseenMessageSet.size() + ")");
        });
    }

    private void updateMessages(EntityChangeEvent<Message> messageEvent){
        if (messageEvent.type() == EntityChangeEventType.ADD) {
            Platform.runLater(() -> {
                Message newMessage = messageEvent.entity();
                DTOFriend currentFriend = friendTable.getSelectionModel().getSelectedItem();
                if (currentFriend != null) {
                    boolean goingToSelectedFriend = newMessage.getTo().stream().anyMatch(u -> u.getId().equals(currentFriend.getFriendId()));
                    if (newMessage.getFrom().getId().equals(currentFriend.getFriendId()) || goingToSelectedFriend) {
                        if (chatTable.getItems().size() < pageSize) {
                            chatTable.getItems().add(messageService.getMessageDTO(newMessage.getId()));
                        }
                        messageCount += 1;
                        int totalMessagePages = Math.max(1, (messageCount + pageSize - 1) / pageSize);

                        previousMessageButton.setDisable(messagePageNumber <= 0);
                        nextMessageButton.setDisable(messagePageNumber + 1 >= totalMessagePages);
                        messagePageLabel.setText("Page " + (messagePageNumber + 1) + " / " + (totalMessagePages));
                    }
                }
                if (!messageEvent.entity().getFrom().getId().equals(currentUser.getId())) {
                    unseenMessageSet.add(messageEvent.entity().getId());
                    updateUnseenMessages();
                }
            });
        }
        else {
            simpleUpdateMessages();
        }
    }

    private void updateFriendRequests(EntityChangeEvent<FriendRequest> friendRequestEvent){
        Platform.runLater(() -> {
            if (friendRequestEvent.type() == EntityChangeEventType.ADD && friendRequestEvent.entity().getTo().equals(currentUser.getId())) {
                unseenFriendRequestCount += 1;
            }
            else if(friendRequestEvent.type() != EntityChangeEventType.ADD){
                unseenFriendRequestCount = 0;
            }
            friendNotificationLabel.setText("New requests: (" + unseenFriendRequestCount + ")");
        });
    }

    public void dispose() {
        friendshipService.removeObserver(friendshipObserver);
        messageService.removeObserver(messageObserver);
    }

    @FXML
    private void onSendMessage(ActionEvent event) {
        try {
            List<User> userList = userService.getUserList(sendToTable.getItems());
            messageStatusLabel.setText("Sending message...");
            messageService.sendMessage(messageField.getText(), currentUser, userList, null)
                    .thenAccept(messageEvent ->
                            Platform.runLater(() -> {
                                messageService.notifyObservers(messageEvent);
                                messageStatusLabel.setText("Message sent at " + DATE_FORMAT.format(LocalDateTime.now()));
                            }))
                    .exceptionally(ex -> {
                        messageStatusLabel.setText("Message not sent!");
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setContentText(ex.getMessage());
                        alert.show();
                        return null;
                    });
        }
        catch (ValidationException | RepositoryException ex){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText(ex.getMessage());
            alert.show();
        }
    }

    @FXML
    private void onReplyMessage(ActionEvent actionEvent) {
        try {
            List<User> userList = userService.getUserList(sendToTable.getItems());
            Long id = chatTable.getSelectionModel().getSelectedItem().id();
            messageStatusLabel.setText("Sending message...");
            messageService.sendMessage(messageField.getText(), currentUser, userList, id)
                    .thenAccept(messageEvent -> Platform.runLater(() -> {
                        messageService.notifyObservers(messageEvent);
                        messageStatusLabel.setText("Message sent at " + DATE_FORMAT.format(LocalDateTime.now()));
                    }))
                    .exceptionally(ex -> {
                        messageStatusLabel.setText("Message not sent!");
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setContentText(ex.getMessage());
                        alert.show();
                        return null;
                    });;
        }
        catch (ValidationException | RepositoryException ex){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText(ex.getMessage());
            alert.show();
        }
    }

    private void updateSendToList(){
        List<SimpleUser> sendFriends = new ArrayList<>(friendSendList);
        sendToTable.getItems().setAll(sendFriends);
        sendToTable.refresh();
    }

    @FXML
    private void onAddFriend(ActionEvent actionEvent) {
        DTOFriend selectedFriend = friendTable.getSelectionModel().getSelectedItem();
        SimpleUser friendTo = new SimpleUser(selectedFriend.getFriendId(),selectedFriend.getFriendLastName(),selectedFriend.getFriendFirstName());
        if(!friendSendList.contains(friendTo)) {
            friendSendList.add(friendTo);
            updateSendToList();
        }
        else{
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("You can't send a message twice to the same friend!");
            alert.show();
        }
    }

    @FXML
    private void onDeleteFriend(ActionEvent actionEvent) {
        SimpleUser selectedFriend = sendToTable.getSelectionModel().getSelectedItem();
        friendSendList.remove(selectedFriend);
        updateSendToList();
    }

    @FXML
    private void onOpenFriendRequestMenu(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/friendRequestForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            FriendRequestController controller = loader.getController();
            controller.setServices(serviceBundle, pageSize, currentUser);
            dialog.setTitle("Friend Requests - " + currentUser.getName() + " " + currentUser.getFirstName());
            dialog.setOnCloseRequest(e -> controller.dispose());

            unseenFriendRequestCount = 0;
            friendNotificationLabel.setText("New requests: (" + unseenFriendRequestCount + ")");

            dialog.show();

            unseenFriendRequestCount = 0;
            friendNotificationLabel.setText("New requests: (" + unseenFriendRequestCount + ")");
        }
        catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("An unexpected error occured: " + e.getMessage());
            alert.show();
        }
    }

    @FXML
    private void onReport(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/reportsForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            ReportController controller = loader.getController();
            controller.initServices(serviceBundle, currentUser);
            dialog.setOnCloseRequest(e -> controller.dispose());
            dialog.show();
        }
        catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("An unexpected error occured: " + e.getMessage());
            alert.show();
        }
    }

    @FXML
    private void onUnfriend(ActionEvent actionEvent) {
        DTOFriend selectedFriendship = friendTable.getSelectionModel().getSelectedItem();
        friendshipService.deleteFriendship(selectedFriendship.getFriendId(),currentUser.getId());
    }
}
