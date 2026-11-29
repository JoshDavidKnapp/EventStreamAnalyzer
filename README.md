# Event Stream Analyzer

A command-line tool that reads IoT / smart-building event records (space-separated
`key=value` lines), classifies each line as a Sensor Reading, Device Event or
Access Record, and writes aggregated statistics to JSON files.

Source code and JUnit tests are included inside the JAR under `source/`.
Open the JAR with any unzip tool to read them.

## Requirements
- Java 17 or newer
- Maven 3.9 or newer (only needed to build from source)

## Build
    mvn clean package

This runs all tests and produces `target/Josh_Knapp_EventStreamAnalyzer.jar`,
a runnable JAR with its one dependency (Gson) bundled inside.

## Run
    java -jar Josh_Knapp_EventStreamAnalyzer.jar --file events.txt --outdir results/

Output: `sensors.json`, `devices.json`, `access.json`. All three are always written;
a category with no records is written as `{}`.

Exit codes: `0` success, `1` bad arguments or input file not found, `2` file read/write error.

## Run the tests
    mvn test
