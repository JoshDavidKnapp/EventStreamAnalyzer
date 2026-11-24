package eventstream.parse;

import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

// Parses lines of key=value pairs
public class KeyValueLineParser implements LineParser{
    //return Optional.empty() if the line is unreadable
    @Override
    public Optional<Map<String, String>> parse(String line){
        if (line==null || line.isBlank()){
            return Optional.empty();
        }

        Map<String, String> fields = new HashMap<>();
        int i = 0; //current position
        int n = line.length();
        
        // skip spaces
        while (i<n){
            while (i < n && Character.isWhitespace(line.charAt(i))){
                i++;
            }
            if (i>=n){
                break;
            }

            // keep going until reach a =
            int keyStart = i;
            while (i < n && line.charAt(i) != '=' && !Character.isWhitespace(line.charAt(i))){
                i++;
            }
            // no = found 
            if (i>=n || line.charAt(i) != '=' || i== keyStart){
                return Optional.empty();
            }
            String key = line.substring(keyStart, i);
            i++; // go past the =

            // read the value
            String value;
            if (i < n && line.charAt(i)=='"'){
                int closingQuote = line.indexOf('"', i+1);
                // if the closing quote is missing
                if (closingQuote==-1){
                    return Optional.empty();
                }
                value=line.substring(i+1, closingQuote);
                i=closingQuote+1;

            }else{
                int valueStart=i;
                while (i<n && !Character.isWhitespace(line.charAt(i))){
                    i++;
                }
                value = line.substring(valueStart, i);

            }

            // save the key/value pair
            fields.put(key, value);


        }
        return Optional.of(fields);

    }
}