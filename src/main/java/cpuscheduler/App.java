package cpuscheduler;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/scheduler-view.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);

        primaryStage.setTitle("CPU Scheduler");
        primaryStage.setScene(scene);
        primaryStage.show();
    }


}
