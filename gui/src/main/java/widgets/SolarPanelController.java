package widgets;

import gui.Controller;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class SolarPanelController extends Controller {
    private final SolarPanelModel model;
    public SolarPanelModel getModel() { return this.model; }

    public SolarPanelController(String id) {
        model = new SolarPanelModel(id);
    }

    @FXML
    private Label id;
    @FXML
    private Label output;

    @Override
    public void initialize() {
        id.textProperty().bind(model.idProperty().map(s->{return "SolarPanel ID: " + s;}));
        output.textProperty().bind(model.outputProperty().asString().map(s->{ return "Current Output: " + s; }));
    }
}
