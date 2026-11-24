package eventstream.classify;

import eventstream.model.Severity;
import eventstream.model.DeviceEvent;

import java.util.Map;
import java.util.Optional;


// device event needs "device" and a severity
public class DeviceEventMatcher implements RecordMatcher<DeviceEvent>{

    @Override
    public Optional<DeviceEvent> match(Map<String, String> fields){
        String device = fields.get("device");
        Optional<Severity> severity = Severity.fromText(fields.get("severity"));

        if (device == null || device.isBlank() || severity.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(new DeviceEvent(device, severity.get()));
    }
}