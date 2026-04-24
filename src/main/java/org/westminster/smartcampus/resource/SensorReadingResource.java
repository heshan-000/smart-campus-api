package org.westminster.smartcampus.resource;

import org.westminster.smartcampus.exception.SensorUnavailableException;
import org.westminster.smartcampus.model.Sensor;
import org.westminster.smartcampus.model.SensorReading;
import org.westminster.smartcampus.service.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final Sensor sensor;
    private final DataStore dataStore = DataStore.getInstance();

    public SensorReadingResource(Sensor sensor) {
        this.sensor = sensor;
    }

    @GET
    public Collection<SensorReading> getHistory() {
        return dataStore.getReadings().getOrDefault(sensor.getId(), new ArrayList<>());
    }

    @POST
    public Response addReading(SensorReading reading) {
        // State Constraint: Maintenance mode check (Part 5.3 of spec)
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor '" + sensor.getId()
                    + "' is currently in MAINTENANCE mode and cannot accept new readings.");
        }

        // Generate ID if missing
        if (reading.getId() == null || reading.getId().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }

        // Set timestamp if missing
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Save reading
        dataStore.addReading(sensor.getId(), reading);

        // Side Effect: Update parent sensor's current value
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
