package dashboard;

import gui.Controller;
import gui.WidgetPanel;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;

public class DashboardController extends Controller {
    private final DashboardModel model;
    public DashboardModel getModel() { return model; }
    public DashboardController() { model = new DashboardModel(); }

    @FXML
    private GridPane grid;
    private int widgetCount = 0;

    @Override
    public void initialize() {
        model.getWidgets().addListener((ListChangeListener<WidgetPanel>) change ->{
            while (change.next()) { // Iterate through all changes (next mutates change into the next change, starting at an invalid change, going to the first one)
                if (change.wasAdded()) { // If this specific change describes items getting added
                    change.getAddedSubList().forEach(w->{
                        Platform.runLater(()->{
                            grid.add(w.getContent(), widgetCount % grid.getColumnCount(), widgetCount / grid.getColumnCount());
                            widgetCount++;
                        });
                    });
                }
            }
        });
    }
}
