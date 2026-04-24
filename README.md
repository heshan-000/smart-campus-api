# Smart Campus: Sensor & Room Management API

**Module:** Client-Server Architectures (5COSC022W)  
**School:** School of Computer Science and Engineering  
**University:** University of Westminster  
**Module Leader:** Hamed Hamzeh  
**Student Name:** M.M.H.D.weerasinghe  
**Submission Date:** 24th April 2026

---

1. Introduction & Project Scope
As the Lead Architect for the "Smart Campus" initiative, I have developed this high-performance RESTful API to manage the university's building infrastructure. The system allows for real-time tracking of Room occupancy and the management of a diverse array of Sensors (Temperature, CO2, etc.).

### Key Features:
- **HATEOAS Discovery**: Self-documenting API navigation from the root.
- **Sub-Resource Locator**: Advanced nesting for sensor historical data.
- **State Enforcement**: Business logic that blocks readings for sensors in maintenance.
- **Global Observability**: Request/Response logging for every API interaction.

### API Resource Hierarchy:
- `/api/v1/` (Root Discovery Endpoint)
- `/api/v1/rooms` (Collection of Campus Rooms)
  - `/{roomId}` (Specific Room Resource)
- `/api/v1/sensors` (Collection of Campus Sensors)
  - `/{sensorId}` (Specific Sensor Resource)
    - `/readings` (Historical Data Sub-resource)

---

## 2. Technology Stack
- **Language**: Java 11
- **Runtime**: JAX-RS (Jersey Implementation)
- **Deployment**: Apache Tomcat 9.0 (WAR Packaging)
- **Build Tool**: Maven
- **Persistence**: Thread-safe in-memory collections (`ConcurrentHashMap`)

---

## 3. Build & Deployment Instructions (NetBeans)

1.  **Open Project**: Open the `smart-campus-api` folder in Apache NetBeans.
2.  **Add Server**: Ensure Apache Tomcat is added in the **Services** tab under **Servers**.
3.  **Clean and Build**: Right-click the project and select **Clean and Build**.
4.  **Run**: Right-click the project and select **Run**. Choose **Apache Tomcat** when prompted.

### Alternative: Command Line (Maven)
1.  **Build WAR**: Run `mvn clean package` in the root directory.
2.  **Locate Artifact**: The file `smart-campus-api.war` will be created in the `target/` folder.
3.  **Deploy**: Copy the `.war` file to your Tomcat `webapps/` directory.

**API URL**: The service will be live at:  
`http://localhost:8080/smart-campus-api/api/v1/`

---

## 4. Postman Demonstration Suite (15 Steps)

I have organized the following 15 tests into a Postman Collection for the video demonstration:

| # | Test Name | Method | Full URL | Expected Status |
|---|---|---|---|---|
| 1 | **Step 01: Show API Information** | GET | `.../api/v1/` | 200 OK |
| 2 | **Step 02: Add a New Room** | POST | `.../api/v1/rooms` | 201 Created |
| 3 | **Step 03: Show All Rooms** | GET | `.../api/v1/rooms` | 200 OK |
| 4 | **Step 04: Show One Room (R10)** | GET | `.../api/v1/rooms/R10` | 200 OK |
| 5 | **Step 05: Fail to Add Sensor (Fake)** | POST | `.../api/v1/sensors` | 422 Unproc. |
| 6 | **Step 06: Add an Active Sensor** | POST | `.../api/v1/sensors` | 201 Created |
| 7 | **Step 07: Add a Maint. Sensor** | POST | `.../api/v1/sensors` | 201 Created |
| 8 | **Step 08: Show All Sensors** | GET | `.../api/v1/sensors` | 200 OK |
| 9 | **Step 09: Show Sensors by Type** | GET | `.../api/v1/sensors?type=CO2` | 200 OK |
| 10| **Step 10: Add a Reading (Success)** | POST | `.../api/v1/sensors/S1/readings` | 201 Created |
| 11| **Step 11: Show Reading History** | GET | `.../api/v1/sensors/S1/readings` | 200 OK |
| 12| **Step 12: Add Reading (Fail - Maint)** | POST | `.../api/v1/sensors/S2/readings` | 403 Forbidden |
| 13| **Step 13: Fail Delete Room (Occupied)** | DELETE| `.../api/v1/rooms/R10` | 409 Conflict |
| 14| **Step 14: Add an Empty Room** | POST | `.../api/v1/rooms` | 201 Created |
| 15| **Step 15: Delete Empty Room (OK)** | DELETE| `.../api/v1/rooms/E1` | 204 No Content |

---

## 5. Conceptual Report (Answers to Specification Questions)

### Part 1: Service Architecture
**Q1: Explain the default lifecycle of a JAX-RS Resource class.**  
**A:** By default, JAX-RS resources are **request-scoped**. Jersey creates a new instance for every request and destroys it after the response. To prevent data loss, I implemented a **Singleton DataStore** with thread-safe collections (`ConcurrentHashMap`), ensuring data persists across these temporary resource instances.

**Q2: Why is HATEOAS a hallmark of advanced RESTful design?**  
**A:** HATEOAS decouples the client from the server’s path structure. By providing links (hypermedia) in the JSON, the API becomes self-guiding. This allows the server to change URLs without breaking the client application, making it much more robust than static documentation.

### Part 2: Room Management
**Q3: Implications of returning only IDs vs full objects in a list?**  
**A:** Returning only IDs saves bandwidth but forces the client to make many separate requests to get data. Returning full objects (like my `/rooms` list) is heavier on the network but much faster for the user, as the UI can be built with just one API call.

**Q4: Is the DELETE operation idempotent in your implementation?**  
**A:** Yes. The first DELETE returns `204 No Content`. Any following DELETE for the same ID returns `404 Not Found`. Although the status code changes, the state of the server (the room being gone) does not change after the first call, which is the definition of idempotency.

### Part 3: Sensor Operations
**Q5: Consequences of sending data in a format other than JSON?**  
**A:** Due to the `@Consumes(MediaType.APPLICATION_JSON)` annotation, JAX-RS will automatically block any other formats. The client will receive an **HTTP 415 Unsupported Media Type** error before the code even runs, protecting the API from invalid data.

**Q6: Contrast @QueryParam with Path Parameters for filtering.**  
**A:** Path parameters are for identifying specific items. Query parameters are for **filtering** collections. Using query parameters (like `?type=CO2`) is superior because it allows for optional, combined filters without creating hundreds of different URL paths.

### Part 4: Sub-Resources
**Q7: Architectural benefits of the Sub-Resource Locator pattern.**  
**A:** It allows for "Separation of Concerns." Instead of one huge class, we delegate logic to a specialized `SensorReadingResource`. This keeps the code clean, modular, and much easier to maintain as the project grows.

### Part 5: Error Handling & Logging
**Q8: Why is 422 more accurate than 404 for missing references?**  
**A:** 404 means the URL is wrong. 422 means the URL is correct and the JSON is valid, but the **content** is wrong (e.g., a Room ID that doesn't exist). It is more semantically precise for validation errors.

**Q9: Risks of exposing Java stack traces.**  
**A:** Stack traces reveal the internal server structure and library versions. An attacker can use this info to find known bugs in those libraries to hack the system. I use a `GlobalExceptionMapper` to hide these traces and show only safe messages.

**Q10: Why use JAX-RS Filters for logging?**  
**A:** Filters handle "cross-cutting concerns." Instead of writing log code in 15 different methods, we write it once in a Filter. This ensures 100% coverage and keeps the business logic clean and easy to read.

---

## 6. Sample CURL Commands (Coursework Specification)

The following commands can be used to test the API directly from the terminal (Ensure the server is running at `http://localhost:8080/smart-campus-api/`):

### A. Root & Rooms
```bash
# Step 01: Root Discovery
curl -X GET http://localhost:8080/smart-campus-api/api/v1/

# Step 02: Add Room R10
curl -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id": "R10", "name": "Computer Lab", "capacity": 25}'

# Step 03: List All Rooms
curl -X GET http://localhost:8080/smart-campus-api/api/v1/rooms

# Step 04: Get Room R10 Details
curl -X GET http://localhost:8080/smart-campus-api/api/v1/rooms/R10
```

### B. Sensors
```bash
# Step 05: Fail to Add Sensor (Invalid Room ID)
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id": "S_ERR", "type": "TEMP", "status": "ACTIVE", "roomId": "NON_EXISTENT"}'

# Step 06: Add Active Sensor S1 to Room R10
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id": "S1", "type": "CO2", "status": "ACTIVE", "roomId": "R10"}'

# Step 07: Add Maintenance Sensor S2 to Room R10
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id": "S2", "type": "TEMP", "status": "MAINTENANCE", "roomId": "R10"}'

# Step 09: Filter Sensors by Type (CO2)
curl -X GET "http://localhost:8080/smart-campus-api/api/v1/sensors?type=CO2"
```

### C. Readings & Deletion
```bash
# Step 10: Post Reading to S1 (Success)
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/S1/readings \
-H "Content-Type: application/json" \
-d '{"id": "RD1", "timestamp": 1713926400, "value": 450.5}'

# Step 11: Get Reading History for S1
curl -X GET http://localhost:8080/smart-campus-api/api/v1/sensors/S1/readings

# Step 12: Post Reading to S2 (Fail - Sensor in Maintenance)
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/S2/readings \
-H "Content-Type: application/json" \
-d '{"id": "RD2", "timestamp": 1713926400, "value": 22.5}'

# Step 13: Delete Room R10 (Fail - Has Sensors)
curl -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/R10

# Step 15: Delete Room E1 (Success - Assuming it is empty)
curl -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/E1
```


