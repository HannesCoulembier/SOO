package devices;

import org.json.JSONObject;
import smartmeter.Inventory;
import smartmeter.SmartMeterState;

import java.util.HashMap;

public class SolarPanelState extends SmartMeterState {

    public SolarPanelState(String id, String panelClass) {
        super(id, panelClass);
    }

    public record StateRecord(Boolean turnedOn, Double output){};

    public final HashMap<Long, StateRecord> states = new HashMap<>();

    @Override
    public void appendStateFromJSON(JSONObject obj) {
        long timeStamp = (long)obj.get("timeStamp");
        synchronized (states) {
            states.put(timeStamp, new StateRecord(
                    (boolean)obj.get("turnedOn"),
                    (Double)obj.get("output")
            ));
        }
    }

    @Override
    public JSONObject getStateAsJSON(Integer lastXSeconds) {
        JSONObject obj = super.getStateAsJSON(lastXSeconds);
        JSONObject timeStamps = new JSONObject();
        synchronized (states) {
            long currentTimeStamp = System.currentTimeMillis();
            states.forEach((stamp, record)->{
                if (stamp <= currentTimeStamp - lastXSeconds* 1000L) return;
                if (stamp > currentTimeStamp) return;
                JSONObject rec = new JSONObject();
                rec.put("turnedOn", record.turnedOn);
                rec.put("output", record.output);
                timeStamps.put(stamp.toString(), rec);
            });
        }
        obj.put("timeStamps", timeStamps);
        return obj;
    }
}
