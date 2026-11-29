package eventstream.model;

import java.util.Optional;


// Severity Levels
public enum Severity{
    CRITICAL,
    ERROR,
    WARN,
    INFO;


    //convert to Severity.whatever
    public static Optional<Severity> fromText(String text){
        for (Severity s : values()){
            if (s.name().equals(text)){
                return Optional.of(s);
            }
        }
        return Optional.empty();
    }
}


