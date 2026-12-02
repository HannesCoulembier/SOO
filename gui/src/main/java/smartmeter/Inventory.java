package smartmeter;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;

public class Inventory {

    final private Map<String, SmartDeviceState> detectedDevices;
    public void addDeviceState(SmartDeviceState smartMeterState) {
        this.detectedDevices.put(smartMeterState.getId(), smartMeterState);
    }
    public Collection<SmartDeviceState> getDetectedDevices() {
        return detectedDevices.values();
    }
    public SmartDeviceState getOrCreateDevice(String id, Callable<SmartDeviceState> constructor) throws Exception {
        if (detectedDevices.containsKey(id))
            return detectedDevices.get(id);
        SmartDeviceState newState = constructor.call();
        addDeviceState(newState);
        return newState;
    }

    private static final Inventory instance = new Inventory();
    public static Inventory getInstance() {
        return instance;
    }

    private Inventory() {
        detectedDevices = new ConcurrentHashMap<>();
    }

}
