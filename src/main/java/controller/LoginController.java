package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import view.DashboardView;

public class LoginController
{
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private Button loginButton;

    @FXML
    private void handleLogin()
    {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if(user.equals("admin") && pass.equals("admin123"))
        {
            Stage stage = (Stage) loginButton.getScene().getWindow();
            DashboardView.show(stage);   //  reuse existing system
        }
        else
        {
            messageLabel.setText("Invalid Credentials");
        }
    }
}