package Controller.Messages;

import Controller.Observers.MVCObserver;
import Domain.Objects.Friendship;
import Domain.Objects.Message;
import Domain.Objects.User;
import Repository.DTO.DTOFriend;
import Service.FriendshipServices.PageFriendshipService;
import Service.MessageServices.PageMessageService;
import Repository.DTO.DTOMessageSender;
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
import util.paging.Page;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ChatController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private TableView<DTOMessageSender> chatTable;
    @FXML private TableColumn<DTOMessageSender, String> senderFirstNameColumn;
    @FXML private TableColumn<DTOMessageSender, String> senderLastNameColumn;
    @FXML private TableColumn<DTOMessageSender, String> messageDateColumn;
    @FXML private TableColumn<DTOMessageSender, String> messageColumn;
    @FXML private TableColumn<DTOMessageSender, String> replyToColumn;
    @FXML private Button previousMessageButton;
    @FXML private Button nextMessageButton;
    @FXML private Label messagePageLabel;

    @FXML private TableView<DTOFriend> friendshipTable;
    @FXML private TableColumn<DTOFriend, Long> friendIdColumn;
    @FXML private TableColumn<DTOFriend, String> friendFirstNameColumn;
    @FXML private TableColumn<DTOFriend, String> friendLastNameColumn;
    @FXML private TableColumn<DTOFriend, String> dateColumn;
    @FXML private Button previousFriendshipButton;
    @FXML private Button nextFriendshipButton;
    @FXML private Label friendshipPageLabel;

    private User currentUser = null;
    private PageFriendshipService friendshipService = null;
    private PageMessageService messageService = null;

    private final MVCObserver<EntityChangeEvent<Friendship>> friendshipObserver = this::updateFriendships;
    private final MVCObserver<EntityChangeEvent<Message>> messageObserver = this::updateMessages;

    private int pageSize = 0;
    private int friendshipPageNumber = 0;
    private int messagePageNumber = 0;

    private ServiceDTO serviceBundle = null;

    public void initServices(ServiceDTO serviceDTO, int pageSize, User currentUser){
        this.serviceBundle = serviceDTO;

        this.friendshipService = serviceDTO.friendshipService();
        this.friendshipService.addObserver(friendshipObserver);

        this.messageService = serviceDTO.pageMessageService();
        this.messageService.addObserver(messageObserver);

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

        senderFirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().senderFirstName()));
        senderLastNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().senderLastName()));
        messageColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().message()));
        messageDateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().date().format(DATE_FORMAT)));
        replyToColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().replyTo()));

        friendshipTable.getSelectionModel().selectedItemProperty().addListener(c -> {
            if(friendshipTable.getSelectionModel().getSelectedItem() != null) {
                simpleUpdateMessages();
            }
        });
    }


    @FXML
    private void onSendMessage(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sendMessageForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            SendMessageController controller = loader.getController();
            controller.initServices(serviceBundle, pageSize, currentUser);
            dialog.setTitle("Send messages");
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
        Page<DTOFriend> page = friendshipService.getUserFriendships(currentUser.getId(),friendshipPageNumber);
        int totalFriendshipPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);

        List<DTOFriend> friendships = new ArrayList<>();
        page.getElementsOnPage().forEach(friendships::add);
        friendshipTable.setItems(FXCollections.observableList(friendships));
        friendshipTable.refresh();

        previousFriendshipButton.setDisable(friendshipPageNumber <= 0);
        nextFriendshipButton.setDisable(friendshipPageNumber + 1 >= totalFriendshipPages);
        friendshipPageLabel.setText("Page " + (friendshipPageNumber + 1) + " / " + (totalFriendshipPages));
    }
    private void updateFriendships(EntityChangeEvent<Friendship> friendshipEvent){

    }
    private void simpleUpdateMessages(){
        DTOFriend currentFriend = friendshipTable.getSelectionModel().getSelectedItem();
        if(currentFriend != null) {
            Page<DTOMessageSender> page = messageService.showConversation(currentUser.getId(), currentFriend.getFriendId(), messagePageNumber);
            int totalMessagePages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);

            List<DTOMessageSender> messageSenders = new ArrayList<>();
            page.getElementsOnPage().forEach(messageSenders::add);
            chatTable.setItems(FXCollections.observableList(messageSenders));
            chatTable.refresh();

            previousMessageButton.setDisable(messagePageNumber <= 0);
            nextMessageButton.setDisable(messagePageNumber + 1 >= totalMessagePages);
            messagePageLabel.setText("Page " + (messagePageNumber + 1) + " / " + (totalMessagePages));
        }
    }
    private void updateMessages(EntityChangeEvent<Message> messageEvent){

    }


    public void dispose() {
        friendshipService.removeObserver(friendshipObserver);
        messageService.removeObserver(messageObserver);
    }
}
