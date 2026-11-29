package eventstream.classify;

import eventstream.model.SensorReading;

import java.util.Map;
import java.util.Optional;

// sensor seading needs a non-blank "sensor" and a numeric "reading"
public class SensorReadingMatcher implements RecordMatcher<SensorReading> {

    @Override
    public Optional<SensorReading> match(Map<String, String> fields) {
        String sensor = fields.get("sensor");
        String readingText = fields.get("reading");

        if (sensor == null || sensor.isBlank() || readingText == null) {
            return Optional.empty();
        }

        double reading;
        try {
            reading = Double.parseDouble(readingText);
        } catch (NumberFormatException e) {
            return Optional.empty();          
        }
        if (!Double.isFinite(reading)) {
            return Optional.empty();       
        }

        return Optional.of(new SensorReading(sensor, reading));
    }
}