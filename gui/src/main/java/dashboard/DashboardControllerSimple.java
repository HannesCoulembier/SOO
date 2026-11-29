package dashboard;

import gui.Controller;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardControllerSimple extends Controller {
    private DashboardModel dashboardModel;
    public void setDashboardModel(DashboardModel model) { this.dashboardModel = model; }

    @FXML
    private Label status;

    @Override
    public void initialize() {
        status.textProperty().bind(dashboardModel.statusMessageProperty());
    }

    @FXML
    private void handleUpdateStatus() {
        dashboardModel.setStatusMessage("Status updated at " + System.currentTimeMillis());
    }
}
