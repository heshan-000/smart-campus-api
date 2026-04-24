package org.westminster.smartcampus.resource;

import org.westminster.smartcampus.exception.ErrorResponse;
import org.westminster.smartcampus.exception.RoomNotEmptyException;
import org.westminster.smartcampus.model.Room;
import org.westminster.smartcampus.service.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collection;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorRoom {

    private final DataStore dataStore = DataStore.getInstance();

    /**
     * GET /api/v1/rooms
     * Returns the full list of all registered rooms.
     */
    @GET
    public Collection<Room> getAllRooms() {
        return dataStore.getRooms().values();
    }

    /**
     * POST /api/v1/rooms
     * Creates a new room. Returns 201 on success.
     */
    @POST
    public Response createRoom(Room room) {
        if (room == null) {
            ErrorResponse err = new ErrorResponse("Bad Request", "Room data is missing.", 400);
            return Response.status(Response.Status.BAD_REQUEST).entity(err).build();
        }
        if (room.getId() == null || room.getId().isBlank()) {
            ErrorResponse err = new ErrorResponse("Bad Request", "Room 'id' field is required.", 400);
            return Response.status(Response.Status.BAD_REQUEST).entity(err).build();
        }
        if (dataStore.getRooms().containsKey(room.getId())) {
            ErrorResponse err = new ErrorResponse("Conflict", "Room with id '" + room.getId() + "' already exists.", 409);
            return Response.status(Response.Status.CONFLICT).entity(err).build();
        }
        dataStore.getRooms().put(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    /**
     * GET /api/v1/rooms/{roomId}
     */
    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = dataStore.getRooms().get(roomId);
        if (room == null) {
            ErrorResponse err = new ErrorResponse("Not Found", "Room '" + roomId + "' does not exist.", 404);
            return Response.status(Response.Status.NOT_FOUND).entity(err).build();
        }
        return Response.ok(room).build();
    }

    /**
     * DELETE /api/v1/rooms/{roomId}
     */
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = dataStore.getRooms().get(roomId);
        if (room == null) {
            ErrorResponse err = new ErrorResponse("Not Found", "Room '" + roomId + "' does not exist.", 404);
            return Response.status(Response.Status.NOT_FOUND).entity(err).build();
        }

        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Cannot delete room '" + roomId + "': it still has sensors assigned.");
        }

        dataStore.getRooms().remove(roomId);
        return Response.noContent().build();
    }
}
