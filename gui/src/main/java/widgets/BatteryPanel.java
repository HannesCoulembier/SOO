package widgets;

import gui.WidgetPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.GridPane;

import java.io.IOException;

public class BatteryPanel extends WidgetPanel {

    public BatteryPanel() {
        setContent(createWidgetPanel().getContent());
    }

    @Override
    public WidgetPanel createWidgetPanel() {
        WidgetPanel res = new WidgetPanel();

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(widgets.BatteryPanel.class.getResource("Battery.fxml"));
        try {
             GridPane dashboardPane = loader.load();
             res.setContent(dashboardPane);
             return res;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
