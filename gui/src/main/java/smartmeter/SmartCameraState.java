package smartmeter;

import org.json.JSONObject;

import java.util.HashMap;

public class SmartCameraState extends SmartDeviceState {

    public SmartCameraState(String id, String panelClass) {
        super(id, panelClass);
    }

    public record StateRecord(Long timeStamp, Boolean turnedOn, String output){};

    private StateRecord state;
    private final Object state_lock = new Object();

    @Override
    public void appendStateFromJSON(JSONObject obj) {
        synchronized (state_lock) {
            state = new StateRecord(
                    obj.getLong("timeStamp"),
                    obj.getBoolean("turnedOn"),
                    obj.getString("output")
            );
        }
    }

    @Override
    public JSONObject getStateAsJSON(Integer lastXSeconds) {
        JSONObject obj = super.getStateAsJSON(lastXSeconds);
        synchronized (state_lock) {
            JSONObject rec = new JSONObject();
            rec.put("timeStamp", state.timeStamp);
            rec.put("turnedOn", state.turnedOn);
            rec.put("output", state.output);
            obj.put("state", rec);
        }
        return obj;
    }
}
