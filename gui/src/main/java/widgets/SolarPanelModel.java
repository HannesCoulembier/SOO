package widgets;

import gui.WidgetModel;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.XYChart;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.List;

public class SolarPanelModel extends WidgetModel {
    private final StringProperty id;
    public StringProperty idProperty() {
        return id;
    }
    public String getId() {
        return id.get();
    }
    public SolarPanelModel(String id) {
        this.id = new SimpleStringProperty(id);
    }

    private final XYChart.Series<Long, Double> output = new XYChart.Series<>();
    public XYChart.Series<Long, Double> outputProperty() {
        return output;
    }

    @Override
    public void applyUpdate(JSONObject dev) {
        JSONObject data = dev.getJSONObject("timeStamps");
        List<XYChart.Data<Long, Double>> outputPairs = data.keySet().stream()
            .map(timestamp -> {
                JSONObject record = data.getJSONObject(timestamp);

                return new XYChart.Data<>(
                        Long.parseLong(timestamp),
                        record.getDouble("output")
                );
            })
            .toList();
        Platform.runLater(()->{
            output.getData().setAll(outputPairs);
        });
    }
}
