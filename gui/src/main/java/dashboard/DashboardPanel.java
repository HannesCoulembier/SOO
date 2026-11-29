package dashboard;

import gui.Controller;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public class DashboardPanel implements PropertyChangeListener {

    private Controller controller;
    private DashboardModel model;
    private AnchorPane content;

    public DashboardPanel() {

        setModel(new DashboardModel());

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(DashboardPanel.class.getResource("DashboardPane.fxml"));

        loader.setControllerFactory((type)->{
            // Make the controller in a factory lambda like this to be able to both
            // 1 set the model before calling initialize and also
            // 2 use the fx:controller specified in the fxml file instead of hardcoding
            //   the DashboardControllerSimple (we are assuming it's inheriting from DashboardController)
            DashboardControllerSimple c = null;
            try {
                c = (DashboardControllerSimple) type.getConstructor().newInstance();
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
            c.setDashboardModel(getModel());
            return c;
        });

        AnchorPane dashboardPane = null;
        try {
            dashboardPane = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        setController(loader.getController());
        setContent(dashboardPane);
    }

    public AnchorPane getContent() {
        return content;
    }
    public void setContent(AnchorPane content) {
        this.content = content;
    }
    public Controller getController() {
        return controller;
    }
    public void setController(Controller controller) {
        this.controller = controller;
    }
    public DashboardModel getModel() {
        return model;
    }
    public void setModel(DashboardModel model) {
        this.model = model;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Hier zal je later de GUI updaten wanneer het model verandert
        System.out.println("CHANGE VIEW!!!!");
    }
}
