module gui {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.desktop;
    requires json;

    requires FrameWork;

    exports gui;
    exports logger;
    exports widgets;
    exports dashboard;

    opens gui to javafx.fxml;
    opens widgets to javafx.fxml;
    opens logger to javafx.fxml;
    opens dashboard to javafx.fxml;
}