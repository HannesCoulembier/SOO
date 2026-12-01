package dashboard;

import eventbroker.Event;
import eventbroker.EventBroker;

import smartmeter.Grabber;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import logger.LogManager;
import network.Network;

import java.io.IOException;
import java.net.InetAddress;

public class DashboardApplication extends javafx.application.Application {

    private Stage primaryStage;
    private int currentPort = -1;

    private boolean checkPort(String input) {
        if (input.matches("\\d+")) {
            int i = Integer.parseInt(input);
            return i < 65536;
        }
        return false;
    }

    private void onLoginButton(TextField portInput, ActionEvent event) {
        String txt = portInput.getText();
        if (checkPort(txt)) {
            currentPort = Integer.parseInt(txt);

            Network network = new Network();
            try {
                network.connect(InetAddress.getLocalHost(), currentPort, true, 5, 1000);
                startDashboard();

                primaryStage.setOnCloseRequest((e)->{
                    EventBroker.getEventBroker().stop();
                    network.terminate();
                });
            } catch (IOException e) {
                System.out.println("Failed to connect");
                portInput.setText("");
            }
        } else {
            portInput.setText("");
        }
    }

    private void startDashboard() {

        EventBroker.getEventBroker().start();
        Grabber grabber = new Grabber();
        
        LogManager logManager = new LogManager(grabber);
        DashboardManager dashboardManager = new DashboardManager();

        Pane logPane = logManager.getLogPanel().getContent();
        Pane dashboardPane = dashboardManager.getDashboardPanel().getContent();

        Text portIndicator = new Text("Currently connected on port: " + currentPort);
        TextField portInput = new TextField();
        portInput.setPromptText("Enter a port");

        Button loginButton = new Button("Connect");

        loginButton.setOnAction((event)-> {
            onLoginButton(portInput, event);
        });
        Pane reconnectPane = new HBox(portIndicator, portInput, loginButton);
        HBox.setMargin(portIndicator, new Insets(10));
        HBox.setMargin(portInput, new Insets(10));
        HBox.setMargin(loginButton, new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(reconnectPane);
        root.setCenter(dashboardPane);
        root.setBottom(logPane);

        Scene testScene = new Scene(root, 1000, 600);
        primaryStage.setScene(testScene);
        primaryStage.show();
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        Text portText = new Text("Port");

        TextField portInput = new TextField();
        portInput.setPromptText("Enter a port");

        Button loginButton = new Button("Start");

        loginButton.setOnAction(event -> {
            onLoginButton(portInput, event);
        });

        VBox root = new VBox(portText, portInput, loginButton);
        root.setAlignment(Pos.CENTER);

        Scene loginScene = new Scene(root, 400, 250);

        primaryStage.setTitle("Login");
        primaryStage.setScene(loginScene);
        primaryStage.show();

        root.requestFocus(); // Makes sure the TextFields are not focused (so you can see the prompt text)
    }
    public static void main(String[] args) {
        launch(args);
    }
}