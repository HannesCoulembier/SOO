package widgets;

import eventbroker.Event;
import gui.WidgetModel;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.json.JSONObject;

public class SolarPanelModel extends WidgetModel {
    private final StringProperty id;
    private final DoubleProperty output = new SimpleDoubleProperty();

    public StringProperty idProperty() {
        return id;
    }
    public String getId() {
        return id.get();
    }
    public SolarPanelModel(String id) {
        this.id = new SimpleStringProperty(id);
    }

    public DoubleProperty outputProperty() {
        return output;
    }
    public Double getOutput() {
        return output.get();
    }
    public void setOutput(Double newOutput) {
        output.set(newOutput);
    }

    @Override
    public void handleEvent(Event e) {
        JSONObject obj = new JSONObject(e.getPayload());
        Platform.runLater(()->{output.setValue((Double)obj.get("output"));});
    }
}
