package eventstream.model;

import java.util.Optional;

public enum AccessResult{
    GRANTED,
    DENIED;

    // convert GRANTED to AccessResult.GRANTED
    public static Optional<AccessResult> fromText(String text){
        for (AccessResult r : values()){
            if (r.name().equals(text)){
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }
}