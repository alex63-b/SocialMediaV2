package Controller.Menu;

import Controller.Messages.ChatController;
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
public class SocialMediaController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private PageUserService userService = null;
    private PageFriendshipService friendshipService = null;
    private PageFriendRequestService friendRequestService = null;

    private int userPageNumber = 0;
    private int friendshipPageNumber = 0;
    private int friendRequestPageNumber = 0 ;

    private int totalUserPages = 1;
    private int totalFriendshipPages = 1;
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

    @FXML private TableView<DTOFriend> friendshipTable;
    @FXML private TableColumn<DTOFriend, Long> friendIdColumn;
    @FXML private TableColumn<DTOFriend, String> friendFirstNameColumn;
    @FXML private TableColumn<DTOFriend, String> friendLastNameColumn;
    @FXML private TableColumn<DTOFriend, String> dateColumn;

    @FXML private Button previousFriendshipButton;
    @FXML private Button nextFriendshipButton;
    @FXML private Label friendshipPageLabel;

    @FXML private TableView<DTOFriendRequestSender> friendRequestTable;
    
    @FXML private TableColumn<DTOFriendRequestSender, Long> fromIdColumn;
    @FXML private TableColumn<DTOFriendRequestSender, String> fromFirstNameColumn;
    @FXML private TableColumn<DTOFriendRequestSender, String> fromLastNameColumn;
    @FXML private TableColumn<DTOFriendRequestSender, String> friendRequestDateColumn;

    @FXML private Button previousFriendRequestButton;
    @FXML private Button nextFriendRequestButton;
    @FXML private Label friendRequestPageLabel;

    @FXML private TextField filterLabel;

    @FXML private Button unfriendButton;
    @FXML private Button sendFriendRequestButton;
    @FXML private Button acceptFriendRequestButton;
    @FXML private Button rejectFriendRequestButton;
    @FXML private TextField nameFilterTextBox;

    private final MVCObserver<EntityChangeEvent<User>> userObserver = (e) -> update();
    private final MVCObserver<EntityChangeEvent<Friendship>> friendshipObserver = (e) -> smallUpdate();
    private final MVCObserver<EntityChangeEvent<FriendRequest>> friendRequestObserver = (e) -> smallUpdate();

    private ServiceDTO serviceBundle = null;


    /**
     * Initializes the paged services and registers this controller as an observer.
     *
     * @param serviceDTO the package of services needed for the controller.
     * @param pageSize the number of rows displayed per page
     */
    public void setServices(ServiceDTO serviceDTO, int pageSize, User selectedUser) {
        this.loggedUser = selectedUser;
        this.serviceBundle = serviceDTO;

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

        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("friendId"));
        friendIdColumn.setVisible(false);
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("friendFirstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("friendLastName"));
        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFriendshipDate().format(DATE_FORMAT)));

        fromIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        fromIdColumn.setVisible(false);
        fromFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("userFirstName"));
        fromLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("userLastName"));
        friendRequestDateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFriendRequestDate().format(DATE_FORMAT)));

        var userSelected = userTable.getSelectionModel().selectedItemProperty().isNull();

        sendFriendRequestButton.disableProperty().bind(userSelected);

        var friendshipSelected = friendshipTable.getSelectionModel().selectedItemProperty().isNull();

        unfriendButton.disableProperty().bind(friendshipSelected);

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

    private void openReports() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/reportsForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            ReportController controller = loader.getController();
            controller.initServices(serviceBundle, loggedUser);
            dialog.setOnCloseRequest(e -> controller.dispose());
            dialog.show();
        }
        catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("An unexpected error occured: " + e.getMessage());
            alert.show();
        }
    }

    /**
     * Deletes the selected user.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onDelete(ActionEvent actionEvent) {
        userService.deleteUser(userTable.getSelectionModel().getSelectedItem().getId());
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
     * Moves to the previous friendship page.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onPreviousFriendship(ActionEvent actionEvent) {
        friendshipPageNumber -= 1;
        updateFriendshipsTable();
    }


    /**
     * Moves to the next friendship page.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onNextFriendship(ActionEvent actionEvent) {
        friendshipPageNumber += 1;
        updateFriendshipsTable();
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
        Page<User> page = userService.findNameOnPage(userPageNumber,nameFilterTextBox.getText());
        totalUserPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
        if (userPageNumber >= totalUserPages) {   // e.g. the last movie of the last page was deleted
            userPageNumber = totalUserPages - 1;
            page = userService.findNameOnPage(userPageNumber,nameFilterTextBox.getText());
        }
        List<User> users = new ArrayList<>();
        page.getElementsOnPage().forEach(users::add);
        userTable.setItems(FXCollections.observableList(users));
        userTable.refresh();
        previousUserButton.setDisable(userPageNumber <= 0);
        nextUserButton.setDisable(userPageNumber + 1 >= totalUserPages);
        userPageLabel.setText("Page " + (userPageNumber + 1) + " / " + (totalUserPages));
    }

    private void updateFriendshipsTable(){
        Page<DTOFriend> page = friendshipService.getUserFriendships(loggedUser.getId(),friendshipPageNumber);
        totalFriendshipPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
        if (friendshipPageNumber >= totalFriendshipPages) {   // e.g. the last movie of the last page was deleted
            friendshipPageNumber = totalFriendshipPages - 1;
            page = friendshipService.getUserFriendships(loggedUser.getId(),friendshipPageNumber);
        }
        List<DTOFriend> friendships = new ArrayList<>();
        page.getElementsOnPage().forEach(friendships::add);
        friendshipTable.setItems(FXCollections.observableList(friendships));
        previousFriendshipButton.setDisable(friendshipPageNumber <= 0);
        nextFriendshipButton.setDisable(friendshipPageNumber + 1 >= totalFriendshipPages);
        friendshipPageLabel.setText("Page " + (friendshipPageNumber + 1) + " / " + (totalFriendshipPages));
    }

    private void updateFriendRequestsTable(){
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
    }

    /**
     * This function handles a repository update notification.
     */
    public void update() {
        try {
            updateUsersTable();
            updateFriendshipsTable();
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
            updateFriendshipsTable();
            updateFriendRequestsTable();
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }


    /**
     * Removes the selected friendship.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onUnfriend(ActionEvent actionEvent) {
        DTOFriend selectedFriendship = friendshipTable.getSelectionModel().getSelectedItem();
        friendshipService.deleteFriendship(selectedFriendship.getFriendId(),loggedUser.getId());
    }

    /**
     * Opens the reports window.
     *
     * @param actionEvent the JavaFX action event
     */
    @FXML
    public void onReport(ActionEvent actionEvent) {
        openReports();
    }

    public void dispose() {
        userService.removeObserver(userObserver);
        friendshipService.removeObserver(friendshipObserver);
        friendRequestService.removeObserver(friendRequestObserver);
    }

    public void onOpenChatMenu(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/chatForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            ChatController controller = loader.getController();
            controller.initServices(serviceBundle, pageSize, loggedUser);
            dialog.setTitle("Chat");
            dialog.setOnCloseRequest(e -> controller.dispose());
            dialog.show();
        }
        catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("An unexpected error occured: " + e.getMessage());
            alert.show();
        }
    }
}
