package view;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminLoginView
{
    public static void show(Stage stage) 
    {
        TextField userField = new TextField();
        userField.setPromptText("Username");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        Button loginBtn = new Button("Login");

        Label msg = new Label();

        loginBtn.setOnAction(e -> 
        {
            String user = userField.getText();
            String pass = passField.getText();

            if(user.equals("admin") && pass.equals("admin123")) 
            {
                DashboardView.show(stage);
            } 
            else 
            {
                msg.setText("Invalid Credentials");
            }
        });

        VBox root = new VBox(15, userField, passField, loginBtn, msg);
        String imagePath = AdminLoginView.class
                .getResource("/images/bg.jpg")
                .toExternalForm();

        root.setStyle(
                "-fx-background-image: url('" + imagePath + "');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center center;"+
                        "-fx-padding: 40;"
        );

        Scene scene = new Scene(root, 400, 300);
        scene.getStylesheets().add(
                AdminLoginView.class.getResource("/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("Admin Login");
        stage.show();
    }
}