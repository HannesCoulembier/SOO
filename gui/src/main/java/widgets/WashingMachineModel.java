package widgets;

import gui.WidgetModel;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.chart.XYChart;
import org.json.JSONObject;

import java.util.Comparator;
import java.util.List;

public class WashingMachineModel extends WidgetModel {
    private final StringProperty id;
    public StringProperty idProperty() {
        return id;
    }
    public String getId() {
        return id.get();
    }
    public WashingMachineModel(String id) {
        this.id = new SimpleStringProperty(id);
    }

    private final XYChart.Series<Long, Double> output = new XYChart.Series<>();
    public XYChart.Series<Long, Double> outputProperty() {
        return output;
    }

    private final BooleanProperty turnedOn = new SimpleBooleanProperty();
    public BooleanProperty turnedOnProperty() { return turnedOn; }

    @Override
    public void applyUpdate(JSONObject dev) {
        JSONObject data = dev.getJSONObject("timeStamps");
        List<XYChart.Data<Long, Double>> outputPairs = data.keySet().stream()
            .map(timestamp -> {
                JSONObject record = data.getJSONObject(timestamp);

                return new XYChart.Data<>(
                        Long.parseLong(timestamp),
                        -record.getDouble("output")
                );
            })
            .toList();

        Boolean mostRecentTurnedOn = data.keySet().stream()
                .max(Comparator.comparingLong(Long::parseLong))
                .map(timestamp -> data.getJSONObject(timestamp).getBoolean("turnedOn"))
                .orElse(null);


        Platform.runLater(()->{
            output.getData().setAll(outputPairs);
            if (mostRecentTurnedOn != null)
                turnedOn.set(mostRecentTurnedOn);
        });
    }
}
