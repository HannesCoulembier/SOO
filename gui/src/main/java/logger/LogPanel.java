package logger;

import dashboard.DashboardPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class LogPanel {
    private AnchorPane content;
    private LogModel model;
    private LogController controller;
    public LogPanel() {

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("LogPane.fxml"));
        try {
            content = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        controller = loader.getController();
        model = controller.getLogModel();
    }
    public AnchorPane getContent() { return content; }
    public void setContent(AnchorPane content) { this.content = content; }
    public LogModel getModel() { return model; }
    public LogController getController() { return controller; }
}
