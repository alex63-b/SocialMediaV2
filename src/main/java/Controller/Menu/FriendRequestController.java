package Controller.Menu;

import Controller.Messages.MainController;
import Controller.Observers.MVCObserver;
import Controller.Reports.ReportController;
import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.DTO.DTOFriendRequestSender;
import Repository.DTO.DTOFriend;
import Repository.Exceptions.RepositoryException;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.PageFriendshipService;
import Service.UserServices.PageUserService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import util.dto.ServiceDTO;
import util.event.EntityChangeEvent;
import util.paging.Page;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Main JavaFX controller for users, friendships, friend requests, and paging.
 */
public class FriendRequestController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private PageUserService userService = null;
    private PageFriendshipService friendshipService = null;
    private PageFriendRequestService friendRequestService = null;

    private int userPageNumber = 0;
    private int friendRequestPageNumber = 0 ;

    private int totalUserPages = 1;
    private int totalFriendRequestPages = 1;

    private int pageSize = 0;
    private User loggedUser = null;

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Long> userIdColumn;
    @FXML private TableColumn<User, String> firstNameColumn;
    @FXML private TableColumn<User, String> lastNameColumn;

    @FXML private Button previousUserButton;
    @FXML private Button nextUserButton;
    @FXML private Label userPageLabel;

    @FXML private TableView<DTOFriendRequestSender> friendRequestTable;
    
    @FXML private TableColumn<DTOFriendRequestSender, Long> fromIdColumn;
    @FXML private TableColumn<DTOFriendRequestSender, String> fromFirstNameColumn;
    @FXML private TableColumn<DTOFriendRequestSender, String> fromLastNameColumn;
    @FXML private TableColumn<DTOFriendRequestSender, String> friendRequestDateColumn;

    @FXML private Button previousFriendRequestButton;
    @FXML private Button nextFriendRequestButton;
    @FXML private Label friendRequestPageLabel;

    @FXML private TextField filterLabel;

    @FXML private Button sendFriendRequestButton;
    @FXML private Button acceptFriendRequestButton;
    @FXML private Button rejectFriendRequestButton;
    @FXML private TextField nameFilterTextBox;

    private final MVCObserver<EntityChangeEvent<User>> userObserver = (e) -> update();
    private final MVCObserver<EntityChangeEvent<Friendship>> friendshipObserver = (e) -> smallUpdate();
    private final MVCObserver<EntityChangeEvent<FriendRequest>> friendRequestObserver = (e) -> smallUpdate();

    /**
     * Initializes the paged services and registers this controller as an observer.
     *
     * @param serviceDTO the package of services needed for the controller.
     * @param pageSize the number of rows displayed per page
     */
    public void setServices(ServiceDTO serviceDTO, int pageSize, User selectedUser) {
        this.loggedUser = selectedUser;

        this.userService = serviceDTO.userService();
        this.userService.addObserver(userObserver);

        this.friendshipService = serviceDTO.friendshipService();
        this.friendshipService.addObserver(friendshipObserver);

        this.friendRequestService = serviceDTO.friendRequestService();
        this.friendRequestService.addObserver(friendRequestObserver);

        this.pageSize = pageSize;
        update();
    }

    @FXML
    private void initialize() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userIdColumn.setVisible(false);
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        fromIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        fromIdColumn.setVisible(false);
        fromFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("userFirstName"));
        fromLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("userLastName"));
        friendRequestDateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFriendRequestDate().format(DATE_FORMAT)));

        var userSelected = userTable.getSelectionModel().selectedItemProperty().isNull();

        sendFriendRequestButton.disableProperty().bind(userSelected);

        var friendRequestSelected = friendRequestTable.getSelectionModel().selectedItemProperty().isNull();

        acceptFriendRequestButton.disableProperty().bind(friendRequestSelected);
        rejectFriendRequestButton.disableProperty().bind(friendRequestSelected);
    }


    /**
     * Applies the entered name filter and refreshes the user table.
     *
     * @param keyEvent the key event that triggered the filter
     */
    @FXML
    public void onModifyNameFilter(KeyEvent keyEvent) {
        userPageNumber = 0;
        update();
    }

    /**
     * Moves to the previous user page.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onPreviousUser(ActionEvent actionEvent) {
        userPageNumber -= 1;
        updateUsersTable();
    }


    /**
     * Moves to the next user page.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onNextUser(ActionEvent actionEvent) {
        userPageNumber += 1;
        updateUsersTable();
    }


    /**
     * Moves to the previous friend-request page.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onPreviousFriendRequest(ActionEvent actionEvent) {
        friendRequestPageNumber -= 1;
        updateFriendRequestsTable();
    }


    /**
     * Moves to the next friend-request page.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onNextFriendRequest(ActionEvent actionEvent) {
        friendRequestPageNumber += 1;
        updateFriendRequestsTable();
    }


    /**
     * Enables selection of the user who will receive a friend request.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onSendFriendRequest(ActionEvent actionEvent) {
        try {
            friendRequestService.sendFriendRequest(loggedUser.getId(), userTable.getSelectionModel().getSelectedItem().getId());
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }


    /**
     * Accepts the selected friend request.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onAcceptFriendRequest(ActionEvent actionEvent) {
        DTOFriendRequestSender friendRequest = friendRequestTable.getSelectionModel().getSelectedItem();
        if(friendRequest != null){
            friendRequestService.acceptFriendRequest(friendRequest.getUserId(), loggedUser.getId());
        }
    }


    /**
     * Rejects the selected friend request.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onRejectFriendRequest(ActionEvent actionEvent) {
        DTOFriendRequestSender friendRequest = friendRequestTable.getSelectionModel().getSelectedItem();
        if(friendRequest != null){
            friendRequestService.rejectFriendRequest(friendRequest.getUserId(), loggedUser.getId());
        }
    }

    private void updateUsersTable(){
        Platform.runLater(() -> {
            Page<User> page = userService.findNameOnPage(userPageNumber, nameFilterTextBox.getText());
            totalUserPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
            if (userPageNumber >= totalUserPages) {   // e.g. the last movie of the last page was deleted
                userPageNumber = totalUserPages - 1;
                page = userService.findNameOnPage(userPageNumber, nameFilterTextBox.getText());
            }
            List<User> users = new ArrayList<>();
            page.getElementsOnPage().forEach(users::add);
            userTable.setItems(FXCollections.observableList(users));
            userTable.refresh();
            previousUserButton.setDisable(userPageNumber <= 0);
            nextUserButton.setDisable(userPageNumber + 1 >= totalUserPages);
            userPageLabel.setText("Page " + (userPageNumber + 1) + " / " + (totalUserPages));
        });
    }

    private void updateFriendRequestsTable(){
        Platform.runLater(() -> {
            Page<DTOFriendRequestSender> page = friendRequestService.showUserFriendRequests(loggedUser.getId(), friendRequestPageNumber);
            totalFriendRequestPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
            if (friendRequestPageNumber >= totalFriendRequestPages) {   // e.g. the last movie of the last page was deleted
                friendRequestPageNumber = totalFriendRequestPages - 1;
                page = friendRequestService.showUserFriendRequests(loggedUser.getId(), friendRequestPageNumber);
            }
            List<DTOFriendRequestSender> friendRequests = new ArrayList<>();
            page.getElementsOnPage().forEach(friendRequests::add);
            friendRequestTable.setItems(FXCollections.observableList(friendRequests));
            previousFriendRequestButton.setDisable(friendRequestPageNumber <= 0);
            nextFriendRequestButton.setDisable(friendRequestPageNumber + 1 >= totalFriendRequestPages);
            friendRequestPageLabel.setText("Page " + (friendRequestPageNumber + 1) + " / " + (totalFriendRequestPages));
        });
    }

    /**
     * This function handles a repository update notification.
     */
    public void update() {
        try {
            updateUsersTable();
            updateFriendRequestsTable();
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }

    private void smallUpdate(){
        try {
            updateFriendRequestsTable();
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }

    public void dispose() {
        userService.removeObserver(userObserver);
        friendshipService.removeObserver(friendshipObserver);
        friendRequestService.removeObserver(friendRequestObserver);
    }
}
