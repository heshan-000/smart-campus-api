package org.westminster.smartcampus.service;

import org.westminster.smartcampus.model.Room;
import org.westminster.smartcampus.model.Sensor;
import org.westminster.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A simple in-memory data store for the Smart Campus API.
 * Uses ConcurrentHashMap to ensure thread safety across multiple requests.
 */
public class DataStore {
    private static final DataStore instance = new DataStore();

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    private DataStore() {
        // Initialize with some dummy data for testing
        Room lib = new Room("LIB-301", "Library Quiet Study", 50);
        rooms.put(lib.getId(), lib);
        
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        sensors.put(s1.getId(), s1);
        lib.getSensorIds().add(s1.getId());
    }

    public static DataStore getInstance() {
        return instance;
    }

    public Map<String, Room> getRooms() { return rooms; }
    public Map<String, Sensor> getSensors() { return sensors; }
    public Map<String, List<SensorReading>> getReadings() { return readings; }

    public void addReading(String sensorId, SensorReading reading) {
        readings.computeIfAbsent(sensorId, k -> new java.util.concurrent.CopyOnWriteArrayList<>()).add(reading);
    }
}
