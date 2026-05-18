/*package app;

import javafx.application.Application;
import javafx.stage.Stage;
import view.AdminLoginView;

public class Main extends Application 
{
    @Override
    public void start(Stage stage) 
    {
        AdminLoginView.show(stage); //Login first
    }

    public static void main(String[] args) 
    {
        launch();
    }
}*/
package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application
{
    @Override
    public void start(Stage stage) throws Exception
    {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/demo.fxml")
        );

        VBox root = loader.load();

        // 🎯 BACKGROUND IMAGE
        String imagePath = getClass()
                .getResource("/images/bg.jpg")
                .toExternalForm();

        root.setStyle(
                "-fx-background-image: url('" + imagePath + "');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center center;"
        );

        Scene scene = new Scene(root, 400, 300);

        //  CSS APPLY
        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("FXML Login");
        stage.show();
    }

    public static void main(String[] args)
    {
        launch();
    }
}