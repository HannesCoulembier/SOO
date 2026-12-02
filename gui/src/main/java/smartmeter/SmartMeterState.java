package smartmeter;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Optional;

public class SmartMeterState extends SmartDeviceState {

    public SmartMeterState(String id, String panelClass) {
        super(id, panelClass);
    }

    public record StateRecord(Double output){};

    public final HashMap<Long, StateRecord> states = new HashMap<>();
    private Double accumulated = 0.0;

    @Override
    public void appendStateFromJSON(JSONObject obj) {
        long timeStamp = (long)obj.get("timeStamp");

        Double out = null;
        try { out = obj.getDouble("output"); } catch (JSONException _) {}
        if (out != null) {
            if (out == 0)
                return;
            accumulated += out;
        }
        synchronized (states) {
            states.put(timeStamp, new StateRecord(accumulated));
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
                rec.put("output", record.output);
                timeStamps.put(stamp.toString(), rec);
            });
        }
        obj.put("timeStamps", timeStamps);
        return obj;
    }
}
