package Controller;

import Controller.Observers.MVCObserver;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.Exceptions.RepositoryException;
import Service.UserServices.PageUserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.event.Event;

/**
 * JavaFX controller for creating a new user or updating an existing one.
 */
public class AddUserController {
    @FXML private TextField passwordField;
    @FXML private TextField usernameField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;

    private PageUserService userService;
    private User oldUser;

    /**
     * Initializes the form with the user service and an optional user to edit.
     *
     * @param userService the service used to persist user changes
     * @param oldUser the user to edit, or {@code null} to create a new user
     */
    public void setService(PageUserService userService, User oldUser){
        this.userService = userService;
        this.oldUser = oldUser;
        if(oldUser != null){
            firstNameField.setText(oldUser.getFirstName());
            lastNameField.setText(oldUser.getName());
        }
    }

    private void close(){
        ((Stage) firstNameField.getScene().getWindow()).close();
    }

    @FXML
    private void onCancel(ActionEvent actionEvent) {
        close();
    }

    @FXML
    private void onSave(ActionEvent actionEvent) {
        try {
            if (oldUser == null) {
                userService.addUser(lastNameField.getText(),firstNameField.getText(),usernameField.getText(),passwordField.getText());
            }
            else {
                userService.updateUser(oldUser.getId(),lastNameField.getText(),firstNameField.getText(),usernameField.getText(),passwordField.getText());
            }
            close();
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }
}
