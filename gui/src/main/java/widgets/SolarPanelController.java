package widgets;

import eventbroker.Event;
import eventbroker.EventPublisher;
import gui.Controller;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.json.JSONObject;

public class SolarPanelController extends Controller {
    private final SolarPanelModel model;
    private final EventPublisher publisher = new EventPublisher();

    public SolarPanelModel getModel() { return this.model; }

    public SolarPanelController(String id) {
        model = new SolarPanelModel(id);
    }

    @FXML
    private Label id;
    @FXML
    private LineChart output;
    @FXML
    private Button toggleButton;

    @Override
    public void initialize() {
        id.textProperty().bind(model.idProperty().map(s->{return "SolarPanel ID: " + s;}));
        output.getData().add(model.outputProperty());

        NumberAxis xAxis = (NumberAxis) output.getXAxis();
        NumberAxis yAxis = (NumberAxis) output.getYAxis();

        model.outputProperty().getData().addListener(
                (ListChangeListener<? super XYChart.Data<Long, Double>>) change -> {
                    ObservableList<XYChart.Data<Long, Double>> points = model.outputProperty().getData();
                    if (points.isEmpty()) return;
                    long minX = points.stream()
                            .mapToLong(XYChart.Data::getXValue)
                            .min()
                            .orElseThrow();
                    long maxX = points.stream()
                            .mapToLong(XYChart.Data::getXValue)
                            .max()
                            .orElseThrow();
                    double minY = points.stream()
                            .mapToDouble(XYChart.Data::getYValue)
                            .min()
                            .orElseThrow();
                    double maxY = points.stream()
                            .mapToDouble(XYChart.Data::getYValue)
                            .max()
                            .orElseThrow();
                    if (minX == maxX) {
                        xAxis.setLowerBound(minX - 1);
                        xAxis.setUpperBound(maxX + 1);
                    } else {
                        xAxis.setLowerBound(minX);
                        xAxis.setUpperBound(maxX);
                    }
                    if (minY == maxY) {
                        yAxis.setLowerBound(minY - 1);
                        yAxis.setUpperBound(maxY + 1);
                    } else {
                        yAxis.setLowerBound(minY);
                        yAxis.setUpperBound(maxY);
                    }
                }
        );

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
