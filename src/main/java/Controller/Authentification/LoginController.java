package Controller.Authentification;

import Controller.Menu.FriendRequestController;
import Controller.Messages.MainController;
import Domain.Objects.User;
import Service.UserServices.PageUserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.dto.ServiceDTO;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    private PageUserService userService = null;
    private ServiceDTO serviceBundle = null;
    int pageSize = 0;

    public void initServices(ServiceDTO serviceDTO, int pageSize){
        this.serviceBundle = serviceDTO;

        this.userService = serviceDTO.userService();

        this.pageSize = pageSize;
    }

    private void openMainForm(User loggedUser){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/mainForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            MainController controller = loader.getController();
            controller.initServices(serviceBundle, pageSize, loggedUser);
            dialog.setOnCloseRequest(e -> controller.dispose());
            dialog.setTitle(loggedUser.getName() + " " + loggedUser.getFirstName());
            dialog.show();
        }
        catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("An unexpected error occured: " + e.getMessage());
            alert.show();
        }
    }

    @FXML
    private void onRegister(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/registerForm.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            RegisterController controller = loader.getController();
            controller.setService(userService, null);
            dialog.show();
        }
        catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("An unexpected error occured: " + e.getMessage());
            alert.show();
        }
    }

    @FXML
    private void onLogin(ActionEvent actionEvent) {
        Optional<User> userOptional = userService.tryLogin(usernameField.getText(),passwordField.getText());
        if(userOptional.isPresent()){
            openMainForm(userOptional.get());
        }
        else{
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("The inserted username/password are wrong!");
            alert.show();
        }
    }
}
