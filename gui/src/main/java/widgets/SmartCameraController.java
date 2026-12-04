package widgets;

import eventbroker.Event;
import eventbroker.EventPublisher;
import gui.Controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.json.JSONObject;

public class SmartCameraController extends Controller {
    private final SmartCameraModel model;
    private final EventPublisher publisher = new EventPublisher();

    public SmartCameraModel getModel() { return this.model; }

    public SmartCameraController(String id) {
        model = new SmartCameraModel(id);
    }

    @FXML
    private Label id;
    @FXML
    private ImageView output;
    @FXML
    private Button toggleButton;

    @Override
    public void initialize() {
        id.textProperty().bind(model.idProperty().map(s->{return "SmartCamera ID: " + s;}));
        output.imageProperty().bind(model.imageStringProperty().map(Image::new));

        toggleButton.addEventFilter(ActionEvent.ACTION, e ->{
            e.consume();
            JSONObject action = new JSONObject();
            action.put("id", model.getId());
            action.put("action", model.turnedOnProperty().get() ? "turnOff" : "turnOn");
            publisher.publishEvent(new Event("Action", action.toString()));
        }); // Turn of the toggle functionality of the button itself (will be handled through our own listener)
        toggleButton.textProperty().bind(model.turnedOnProperty().map(t->t?"On: Turn Off":"Off: Turn On"));
    }
}
