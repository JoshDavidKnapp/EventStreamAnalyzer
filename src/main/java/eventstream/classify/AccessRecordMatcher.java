package eventstream.classify;

import eventstream.model.AccessRecord;
import eventstream.model.AccessResult;

import java.util.Map;
import java.util.Optional;


public class AccessRecordMatcher implements RecordMatcher<AccessRecord> {

    @Override
    public Optional<AccessRecord> match(Map<String, String> fields) {
        String user = fields.get("user");
        String door = fields.get("door");
        Optional<AccessResult> result = AccessResult.fromText(fields.get("result"));
        String durationText = fields.get("duration_ms");

        if (user == null || user.isBlank()
                || door == null || door.isBlank()
                || result.isEmpty()
                || durationText == null) {
            return Optional.empty();
        }

        int durationMs;
        try {
            durationMs = Integer.parseInt(durationText);
        } catch (NumberFormatException e) {
            return Optional.empty();        
        }

        return Optional.of(new AccessRecord(user, door, result.get(), durationMs));
    }
}