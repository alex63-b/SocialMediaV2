package Controller;

import Controller.Observers.MVCObserver;
import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.DTO.DTOFriendRequest;
import Repository.DTO.DTOFriendship;
import Repository.Exceptions.RepositoryException;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.PageFriendshipService;
import Service.ReportServices.ReportService;
import Service.UserServices.PageUserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import util.event.EntityChangeEvent;
import util.paging.Page;

import java.io.IOException;
import java.time.LocalDateTime;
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
    private ReportService reportService = null;

    private int userPageNumber = 0;
    private int friendshipPageNumber = 0;
    private int friendRequestPageNumber = 0 ;

    private int totalUserPages = 1;
    private int totalFriendshipPages = 1;
    private int totalFriendRequestPages = 1;

    private int pageSize = 0;
    private User selectedUser = null;
    private boolean friendRequestMode = false;
    @FXML private Button reportButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    @FXML private TableView<User> selectedUserTable;
    @FXML private TableColumn<User, Long> selectedUserIdColumn;
    @FXML private TableColumn<User, String> selectedFirstNameColumn;
    @FXML private TableColumn<User, String> selectedLastNameColumn;

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Long> userIdColumn;
    @FXML private TableColumn<User, String> firstNameColumn;
    @FXML private TableColumn<User, String> lastNameColumn;

    @FXML private Button previousUserButton;
    @FXML private Button nextUserButton;
    @FXML private Label userPageLabel;

    @FXML private TableView<DTOFriendship> friendshipTable;
    @FXML private TableColumn<DTOFriendship, Long> friendIdColumn;
    @FXML private TableColumn<DTOFriendship, String> friendFirstNameColumn;
    @FXML private TableColumn<DTOFriendship, String> friendLastNameColumn;
    @FXML private TableColumn<DTOFriendship, String> dateColumn;

    @FXML private Button previousFriendshipButton;
    @FXML private Button nextFriendshipButton;
    @FXML private Label friendshipPageLabel;

    @FXML private TableView<DTOFriendRequest> friendRequestTable;
    
    @FXML private TableColumn<DTOFriendRequest, Long> fromIdColumn;
    @FXML private TableColumn<DTOFriendRequest, String> fromFirstNameColumn;
    @FXML private TableColumn<DTOFriendRequest, String> fromLastNameColumn;
    @FXML private TableColumn<DTOFriendRequest, String> friendRequestDateColumn;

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


    /**
     * Initializes the paged services and registers this controller as an observer.
     *
     * @param userService the paged user service
     * @param friendshipService the paged friendship service
     * @param friendRequestService the paged friend-request service
     * @param pageSize the number of rows displayed per page
     */
    public void setServices(PageUserService userService, PageFriendshipService friendshipService, PageFriendRequestService friendRequestService, ReportService reportService, int pageSize) {
        this.userService = userService;
        this.userService.addObserver(userObserver);

        this.friendshipService = friendshipService;
        this.friendshipService.addObserver(friendshipObserver);

        this.friendRequestService = friendRequestService;
        this.friendRequestService.addObserver(friendRequestObserver);

        this.reportService = reportService;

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
        deleteButton.disableProperty().bind(userSelected);
        updateButton.disableProperty().bind(userSelected);
        reportButton.disableProperty().bind(userSelected);

        var friendshipSelected = friendshipTable.getSelectionModel().selectedItemProperty().isNull();

        unfriendButton.disableProperty().bind(friendshipSelected);

        var friendRequestSelected = friendRequestTable.getSelectionModel().selectedItemProperty().isNull();

        acceptFriendRequestButton.disableProperty().bind(friendRequestSelected);
        rejectFriendRequestButton.disableProperty().bind(friendRequestSelected);

        userTable.getSelectionModel().selectedItemProperty().addListener((observable, old_user, new_user) -> {
            if(friendRequestMode && new_user != null){
                try {
                    friendRequestService.sendFriendRequest(selectedUser.getId(), new_user.getId());
                }
                catch (ValidationException | RepositoryException | IllegalArgumentException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setContentText(e.getMessage());
                    alert.show();
                }
                finally {
                    friendRequestMode = false;
                }
            }
            if(!friendRequestMode && new_user != null) {
                this.selectedUser = new_user;

                friendshipPageNumber = 0;
                friendRequestPageNumber = 0;

                smallUpdate();
            }
        });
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

    private void openForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/addUserForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            AddUserController controller = loader.getController();
            controller.setService(userService, user);
            dialog.show();
        }
        catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("An unexpected error occured: " + e.getMessage());
            alert.show();
        }
    }

    private void openReports() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/reportsForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            ReportController controller = loader.getController();
            controller.initServices(reportService, userService, friendshipService, friendRequestService, selectedUser);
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
     * Opens the form for creating a new user.
     */
    @FXML
    public void onAdd(){
        openForm(null);
    }


    /**
     * Opens the form for updating the selected user.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onUpdate(ActionEvent actionEvent) {
        openForm(selectedUser);
    }


    /**
     * Deletes the selected user.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onDelete(ActionEvent actionEvent) {
        userService.deleteUser(selectedUser.getId());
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
        friendRequestMode = true;
    }


    /**
     * Accepts the selected friend request.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onAcceptFriendRequest(ActionEvent actionEvent) {
        DTOFriendRequest friendRequest = friendRequestTable.getSelectionModel().getSelectedItem();
        if(friendRequest != null){
            friendRequestService.acceptFriendRequest(friendRequest.getUserId(), selectedUser.getId());
        }
    }


    /**
     * Rejects the selected friend request.
     *
     * @param actionEvent the action that invoked the handler
     */
    @FXML
    public void onRejectFriendRequest(ActionEvent actionEvent) {
        DTOFriendRequest friendRequest = friendRequestTable.getSelectionModel().getSelectedItem();
        if(friendRequest != null){
            friendRequestService.rejectFriendRequest(friendRequest.getUserId(), selectedUser.getId());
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
        if(selectedUser != null) {
            Page<DTOFriendship> page = friendshipService.getUserFriendships(selectedUser.getId(),friendshipPageNumber);
            totalFriendshipPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
            if (friendshipPageNumber >= totalFriendshipPages) {   // e.g. the last movie of the last page was deleted
                friendshipPageNumber = totalFriendshipPages - 1;
                page = friendshipService.getUserFriendships(selectedUser.getId(),friendshipPageNumber);
            }
            List<DTOFriendship> friendships = new ArrayList<>();
            page.getElementsOnPage().forEach(friendships::add);
            friendshipTable.setItems(FXCollections.observableList(friendships));
            previousFriendshipButton.setDisable(friendshipPageNumber <= 0);
            nextFriendshipButton.setDisable(friendshipPageNumber + 1 >= totalFriendshipPages);
            friendshipPageLabel.setText("Page " + (friendshipPageNumber + 1) + " / " + (totalFriendshipPages));
        }
        else{
            friendshipTable.setItems(FXCollections.observableList(List.of()));
        }
    }

    private void updateFriendRequestsTable(){
        if(selectedUser != null) {
            Page<DTOFriendRequest> page = friendRequestService.showUserFriendRequests(selectedUser.getId(), friendRequestPageNumber);
            totalFriendRequestPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
            if (friendRequestPageNumber >= totalFriendRequestPages) {   // e.g. the last movie of the last page was deleted
                friendRequestPageNumber = totalFriendRequestPages - 1;
                page = friendRequestService.showUserFriendRequests(selectedUser.getId(), friendRequestPageNumber);
            }
            List<DTOFriendRequest> friendRequests = new ArrayList<>();
            page.getElementsOnPage().forEach(friendRequests::add);
            friendRequestTable.setItems(FXCollections.observableList(friendRequests));
            previousFriendRequestButton.setDisable(friendRequestPageNumber <= 0);
            nextFriendRequestButton.setDisable(friendRequestPageNumber + 1 >= totalFriendRequestPages);
            friendRequestPageLabel.setText("Page " + (friendRequestPageNumber + 1) + " / " + (totalFriendRequestPages));
        }
        else{
            friendRequestTable.setItems(FXCollections.observableList(List.of()));
        }
    }

    /**
     * This function handles a repository update notification.
     */
    public void update() {
        try {
            selectedUser = null;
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
        DTOFriendship selectedFriendship = friendshipTable.getSelectionModel().getSelectedItem();
        friendshipService.deleteFriendship(selectedFriendship.getFriendId(),selectedUser.getId());
    }

    /**
     * Handles cancellation of a pending friend request.
     *
     * @param actionEvent the JavaFX action event
     */
    @FXML
    public void onCancelFriendRequest(ActionEvent actionEvent) {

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
}
