package smartmeter;

import org.json.JSONObject;

public abstract class SmartDeviceState {

    private final String id;
    private final String panelClass;

    public String getId() {
        return id;
    }
    public String getPanelClass() {
        return panelClass;
    }

    public SmartDeviceState(String id, String panelClass) {
        this.id = id;
        this.panelClass = panelClass;
    }

    public abstract void appendStateFromJSON(JSONObject obj);
    public JSONObject getStateAsJSON(Integer lastXSeconds) {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("panelClass", panelClass);
        return obj;
    }
}
