package org.westminster.smartcampus.resource;

import org.westminster.smartcampus.exception.ErrorResponse;
import org.westminster.smartcampus.exception.LinkedResourceNotFoundException;
import org.westminster.smartcampus.model.Room;
import org.westminster.smartcampus.model.Sensor;
import org.westminster.smartcampus.service.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collection;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore dataStore = DataStore.getInstance();

    /**
     * GET /api/v1/sensors
     * GET /api/v1/sensors?type=CO2
     *
     * Returns all sensors, optionally filtered by the 'type' query parameter.
     * The @QueryParam annotation binds the 'type' URL query string value to the
     * method parameter.
     * If the parameter is absent, 'type' will be null and all sensors are returned.
     */
    @GET
    public Collection<Sensor> getSensors(@QueryParam("type") String type) {
        if (type != null && !type.isBlank()) {
            return dataStore.getSensors().values().stream()
                    .filter(s -> s.getType() != null && s.getType().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
        }
        return dataStore.getSensors().values();
    }

    /**
     * POST /api/v1/sensors
     *
     * Registers a new sensor. Validates that:
     * 1. The sensor ID is present and not blank.
     * 2. The sensor ID is not already in use.
     * 3. The referenced roomId actually exists in the system.
     *
     * If the roomId does not exist, a LinkedResourceNotFoundException is thrown,
     * which is mapped to HTTP 422 Unprocessable Entity by its ExceptionMapper.
     */
    @POST
    public Response createSensor(Sensor sensor) {
        // Validate sensor ID
        if (sensor.getId() == null || sensor.getId().isBlank()) {
            ErrorResponse err = new ErrorResponse("Bad Request", "Sensor 'id' field is required.", 400);
            return Response.status(Response.Status.BAD_REQUEST).entity(err).build();
        }

        // Check for duplicate sensor ID
        if (dataStore.getSensors().containsKey(sensor.getId())) {
            ErrorResponse err = new ErrorResponse(
                    "Conflict",
                    "A sensor with id '" + sensor.getId() + "' already exists.",
                    409);
            return Response.status(Response.Status.CONFLICT).entity(err).build();
        }

        // Validate linked room exists (throws LinkedResourceNotFoundException -> HTTP
        // 422)
        String roomId = sensor.getRoomId();
        Room room = dataStore.getRooms().get(roomId);
        if (room == null) {
            throw new LinkedResourceNotFoundException(
                    "Cannot register sensor: roomId '" + roomId + "' does not exist in the system.");
        }

        // Persist sensor and update the room's sensor list
        dataStore.getSensors().put(sensor.getId(), sensor);
        room.getSensorIds().add(sensor.getId());

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    /**
     * Sub-Resource Locator: delegates all /sensors/{sensorId}/readings paths
     * to a dedicated SensorReadingResource class.
     *
     * This method does NOT carry a @GET, @POST, etc. annotation — it is a
     * locator, not a handler. JAX-RS calls it first to obtain the sub-resource
     * object, then dispatches the actual HTTP verb to that object.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        Sensor sensor = dataStore.getSensors().get(sensorId);
        if (sensor == null) {
            ErrorResponse err = new ErrorResponse("Not Found", "Sensor '" + sensorId + "' does not exist.", 404);
            throw new WebApplicationException(
                    Response.status(Response.Status.NOT_FOUND).entity(err).build());
        }
        return new SensorReadingResource(sensor);
    }
}
