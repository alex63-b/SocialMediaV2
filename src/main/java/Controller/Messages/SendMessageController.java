package Controller.Messages;

import Controller.Observers.MVCObserver;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Repository.DTO.DTOFriend;
import Repository.DTO.DTOSimpleUser;
import Service.FriendshipServices.PageFriendshipService;
import Service.MessageServices.PageMessageService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import util.dto.ServiceDTO;
import util.event.EntityChangeEvent;
import util.event.EntityChangeEventType;
import util.paging.Page;

import java.time.format.DateTimeFormatter;
import java.util.*;

public class SendMessageController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private TextField messageField;

    @FXML private TableView<DTOFriend> friendshipTable;
    @FXML private TableColumn<DTOFriend, Long> friendIdColumn;
    @FXML private TableColumn<DTOFriend, String> friendFirstNameColumn;
    @FXML private TableColumn<DTOFriend, String> friendLastNameColumn;
    @FXML private TableColumn<DTOFriend, String> dateColumn;
    @FXML private Button previousFriendshipButton;
    @FXML private Button nextFriendshipButton;
    @FXML private Label friendshipPageLabel;

    @FXML private TableView<DTOSimpleUser> sendToTable;
    @FXML private TableColumn<DTOSimpleUser,Long> toId;
    @FXML private TableColumn<DTOSimpleUser,String> toFirstNameColumn;
    @FXML private TableColumn<DTOSimpleUser,String> toLastNameColumn;
    @FXML private Button addFriendButton;
    @FXML private Button removeFriendButton;

    private PageFriendshipService friendshipService = null;
    private PageMessageService messageService = null;
    private User currentUser = null;

    private final MVCObserver<EntityChangeEvent<Friendship>> friendshipObserver = this::updateFriendships;
    private int friendshipPageNumber = 0;
    private int pageSize = 0;

    private final Set<DTOSimpleUser> friendSendList = new HashSet<>();

    @FXML
    private void initialize(){
        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("friendId"));
        friendIdColumn.setVisible(false);
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("friendFirstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("friendLastName"));
        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFriendshipDate().format(DATE_FORMAT)));

        toId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        toId.setVisible(false);
        toFirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().firstName()));
        toLastNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().lastName()));

        var friendSelected = friendshipTable.getSelectionModel().selectedItemProperty().isNull();
        addFriendButton.disableProperty().bind(friendSelected);

        var messageFriendSelected = sendToTable.getSelectionModel().selectedItemProperty().isNull();
        removeFriendButton.disableProperty().bind(messageFriendSelected);
    }

    public void initServices(ServiceDTO serviceDTO, int pageSize, User currentUser){
        this.friendshipService = serviceDTO.friendshipService();
        this.friendshipService.addObserver(friendshipObserver);

        this.messageService = serviceDTO.pageMessageService();

        this.currentUser = currentUser;
        this.pageSize = pageSize;

        simpleUpdateFriendships();
    }

    @FXML
    private void onSendMessage(ActionEvent event) {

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

    @FXML
    private void onAddFriend(ActionEvent event) {
        DTOFriend selectedFriend = friendshipTable.getSelectionModel().getSelectedItem();
        DTOSimpleUser friendTo = new DTOSimpleUser(selectedFriend.getFriendId(),selectedFriend.getFriendLastName(),selectedFriend.getFriendFirstName());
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
    private void onDeleteFriend(ActionEvent event) {
        DTOSimpleUser selectedFriend = sendToTable.getSelectionModel().getSelectedItem();
        friendSendList.remove(selectedFriend);
        updateSendToList();
    }

    public void dispose() {
        friendshipService.removeObserver(friendshipObserver);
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

    private void updateSendToList(){
        List<DTOSimpleUser> sendFriends = new ArrayList<>(friendSendList);
        sendToTable.setItems(FXCollections.observableList(sendFriends));
        sendToTable.refresh();
    }
}
