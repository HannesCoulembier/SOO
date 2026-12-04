package widgets;

import gui.WidgetModel;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.scene.chart.XYChart;
import javafx.scene.image.Image;
import org.json.JSONObject;

import java.util.Comparator;
import java.util.List;

public class SmartCameraModel extends WidgetModel {
    private final StringProperty id;
    public StringProperty idProperty() {
        return id;
    }
    public String getId() {
        return id.get();
    }
    public SmartCameraModel(String id) {
        this.id = new SimpleStringProperty(id);
    }

    private final BooleanProperty turnedOn = new SimpleBooleanProperty();
    public BooleanProperty turnedOnProperty() { return turnedOn; }

    private final LongProperty latestUpdate = new SimpleLongProperty();
    public LongProperty latestUpdateProperty() { return latestUpdate; }

    private final StringProperty imageString = new SimpleStringProperty();
    public StringProperty imageStringProperty() { return imageString; }

    @Override
    public void applyUpdate(JSONObject dev) {
        JSONObject state = dev.getJSONObject("state");
        long timeStamp = state.getLong("timeStamp");
        String image = state.getString("output");
        boolean turnedOnState = state.getBoolean("turnedOn");

        Platform.runLater(()->{
            latestUpdate.set(timeStamp);
            imageString.set(image);
            turnedOn.set(turnedOnState);
        });
    }
}
