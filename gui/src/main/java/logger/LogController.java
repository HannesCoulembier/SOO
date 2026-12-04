package logger;

import gui.Controller;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

public class LogController extends Controller {
    private final LogModel model;
    public LogController() {
        this.model = new LogModel();
        this.model.setShownLogsCount(10);
    }
    public LogModel getLogModel() { return this.model; }

    @FXML
    private TextArea logArea;

    @Override
    public void initialize() {
        logArea.textProperty().bind(model.logTextProperty());
    }
}
