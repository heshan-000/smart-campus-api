package org.westminster.smartcampus.config;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;
import org.westminster.smartcampus.resource.*;
import org.westminster.smartcampus.exception.*;
import org.westminster.smartcampus.filter.*;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        
        // Resources
        classes.add(DiscoveryResource.class);
        classes.add(SensorRoom.class); // Correct class per spec
        classes.add(SensorResource.class);
        
        // Exception Mappers
        classes.add(RoomNotEmptyExceptionMapper.class);
        classes.add(LinkedResourceNotFoundExceptionMapper.class);
        classes.add(SensorUnavailableExceptionMapper.class);
        classes.add(GlobalExceptionMapper.class);
        
        // Filters
        classes.add(LoggingFilter.class);
        
        return classes;
    }
}
