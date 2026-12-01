package smartmeter;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;

public class Inventory {

    final private Map<String, SmartMeterState> detectedDevices;
    public void addDeviceState(SmartMeterState smartMeterState) {
        this.detectedDevices.put(smartMeterState.getId(), smartMeterState);
    }
    public Collection<SmartMeterState> getDetectedDevices() {
        return detectedDevices.values();
    }
    public SmartMeterState getOrCreateDevice(String id, Callable<SmartMeterState> constructor) throws Exception {
        if (detectedDevices.containsKey(id))
            return detectedDevices.get(id);
        SmartMeterState newState = constructor.call();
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
