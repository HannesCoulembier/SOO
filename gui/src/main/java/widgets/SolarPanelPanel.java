package widgets;

import gui.Controller;
import gui.WidgetPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public class SolarPanelPanel extends WidgetPanel {

    final private SolarPanelController controller;

    public SolarPanelPanel(String id) {
        super(id);

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("SolarPanel.fxml"));

        loader.setControllerFactory((type)->{
            Controller c = null;
            try {
                c = (Controller) type.getDeclaredConstructor(String.class).newInstance(id);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
            return c;
        });

        Pane dashboardPane = null;
        try {
            dashboardPane = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        controller = loader.getController();
        setModel(controller.getModel());
        setContent(dashboardPane);
    }
}
