import javafx.application.Application;
import javafx.stage.Stage;
import views.LoginView;

public class App extends Application
{
    @Override
    public void start(Stage primaryStage)
    {
        LoginView loginView = new LoginView();
        primaryStage.setTitle("ABC Company - Payroll System v1.0");
        primaryStage.setScene(loginView.createScene(primaryStage));
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
