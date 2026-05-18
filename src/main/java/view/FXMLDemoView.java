package view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class FXMLDemoView
{
    public static void show(Stage stage)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(
                    FXMLDemoView.class.getResource("/demo.fxml")
            );

            Parent root = loader.load();

            stage.setScene(new Scene(root, 400, 300));
            stage.setTitle("FXML Login");
            stage.show();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}