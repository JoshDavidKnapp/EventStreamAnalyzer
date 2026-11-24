package eventstream.parse;

import java.util.Optional;
import java.util.Map;

/** Interface */
public interface LineParser {

    /** Returns the fields on the line or Optional.empty() if the line is corrupt/incomplete */
    Optional<Map<String, String>> parse(String line);
    
}