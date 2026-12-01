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

/**
 * JavaFX controller for creating a new user or updating an existing one.
 */
public class AddUserController implements MVCObserver {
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
        userService.addObserver(this);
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
    /**
     * Cancels the operation and closes the form.
     *
     * @param actionEvent the action that invoked the handler
     */
    public void onCancel(ActionEvent actionEvent) {
        userService.removeObserver(this);
        close();
    }

    @FXML
    /**
     * Validates and saves the user, then closes the form.
     *
     * @param actionEvent the action that invoked the handler
     */
    public void onSave(ActionEvent actionEvent) {
        try {
            if (oldUser == null) {
                userService.addUser(lastNameField.getText(),firstNameField.getText());
            }
            else {
                userService.updateUser(oldUser.getId(),lastNameField.getText(),firstNameField.getText());
            }
            userService.removeObserver(this);
            close();
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }

    /**
     * This function handles a repository update notification.
     */
    @Override
    public void update() {

    }
}
