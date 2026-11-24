package eventstream.aggregate;

import java.util.Map;

// Strategy Interface collects records and somputes stats, each type with its own implementation
public interface Aggregator<Type>{
    void add(Type record);

    Map<String, Object> results();
}