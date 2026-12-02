package widgets;

import eventbroker.EventPublisher;
import gui.Controller;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

public class SmartMeterController extends Controller {
    private final SmartMeterModel model;
    private final EventPublisher publisher = new EventPublisher();

    public SmartMeterModel getModel() { return this.model; }

    public SmartMeterController(String id) {
        model = new SmartMeterModel(id);
    }

    @FXML
    private Label id;
    @FXML
    private LineChart output;

    @Override
    public void initialize() {
        id.textProperty().bind(model.idProperty().map(s->{return "SmartMeter ID: " + s;}));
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
    }
}
