package gui;

import javafx.scene.layout.Pane;

public class WidgetPanel {
    private WidgetModel model;
    public WidgetModel getModel() { return model; }
    public void setModel(WidgetModel model) { this.model = model; }

    private final String id;
    public String getId() { return id; }
    public WidgetPanel(String id) {
        this.id = id;
    }

    private Pane content = null;
    public Pane getContent() {
        return content;
    }
    public void setContent(Pane content) {
        this.content = content;
    }
}
