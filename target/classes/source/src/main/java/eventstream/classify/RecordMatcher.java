package eventstream.classify;

import java.util.Map;
import java.util.Optional;


// returns the record if it is of that type
public interface RecordMatcher<Type> {
    Optional<Type> match(Map<String, String> fields);
}