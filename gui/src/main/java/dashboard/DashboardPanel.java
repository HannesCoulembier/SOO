package dashboard;

import gui.Controller;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class DashboardPanel {

    private DashboardController controller;
    private DashboardModel model;
    private AnchorPane content;

    public DashboardPanel() {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(DashboardPanel.class.getResource("DashboardPane.fxml"));

        AnchorPane dashboardPane = null;
        try {
            dashboardPane = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        setController(loader.getController());
        setModel(controller.getModel());
        setContent(dashboardPane);
    }

    public AnchorPane getContent() {
        return content;
    }
    public void setContent(AnchorPane content) {
        this.content = content;
    }
    public Controller getController() {
        return controller;
    }
    public void setController(DashboardController controller) {
        this.controller = controller;
    }
    public DashboardModel getModel() {
        return model;
    }
    public void setModel(DashboardModel model) {
        this.model = model;
    }
}
