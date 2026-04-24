package org.westminster.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> getDiscovery() {
        Map<String, Object> discovery = new java.util.LinkedHashMap<>();
        discovery.put("version", "1.0.0");
        discovery.put("description", "Smart Campus Sensor & Room Management API");
        discovery.put("contact", "admin@westminster.ac.uk");

        Map<String, String> links = new java.util.LinkedHashMap<>();
        links.put("self",    "/smart-campus-api/api/v1/");
        links.put("rooms",   "/smart-campus-api/api/v1/rooms");
        links.put("sensors", "/smart-campus-api/api/v1/sensors");
        discovery.put("links", links);

        return discovery;
    }
}
