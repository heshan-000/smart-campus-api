# mart Campus API

Module: 5COSC022W – Client-Server Architectures
Coursework: REST API Design & Implementation

# Overview of the API Design

This project implements a RESTful Smart Campus API using JAX-RS (Jersey).
The application is developed using Apache NetBeans and deployed on Apache Tomcat.

The system models a university smart campus environment with three core resources:

Room → Represents physical locations
Sensor → Devices assigned to rooms
SensorReading → Historical data recorded by sensors


# Design Principles

Resource-based architecture
Proper use of HTTP methods (GET, POST, DELETE)
Meaningful HTTP status codes
Nested resources (/sensors/{id}/readings)
Query parameters for filtering (?type=CO2)
In-memory data structures (HashMap, ArrayList)
Sub-Resource Locator pattern for nested resources

# Technologies Used

Java
JAX-RS (Jersey)
Maven
Apache NetBeans
Apache Tomcat

# Setup & Run Instructions

## Clone the Repository
git clone https://github.com/heshan-000/smart-campus-api.git
cd smart-campus-api

## Step 1: Configure Tomcat in NetBeans (First Time Only)
Open NetBeans
Go to Services → Servers
Right-click → Add Server
Select Apache Tomcat
Choose installation directory
Finish setup

## Step 2: Open Project
File → Open Project
Select the project folder

## Step 3: Assign Server
Right-click project → Properties
Go to Run
Set:
Server → Apache Tomcat
Context Path → /smart-campus-api

## Step 4: Clean and Build

Right-click → Clean and Build

## Step 5: Run Project

Right-click → Run

# API Base URL
http://localhost:8080/smart-campus-api/api/v1/

# API Endpoints

## Rooms

GET    /rooms
POST   /rooms
GET    /rooms/{id}
DELETE /rooms/{id}

## Sensors

GET    /sensors
POST   /sensors
GET    /sensors?type=CO2

## Sensor Readings

GET    /sensors/{id}/readings
POST   /sensors/{id}/readings

# Sample curl Commands

## 1. Discovery
curl -X GET http://localhost:8080/smart-campus-api/api/v1/

## 2. Create Room
curl -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id":"R10","name":"Lab 10","capacity":20}'

## 3. Get All Rooms
curl -X GET http://localhost:8080/smart-campus-api/api/v1/rooms

## 4. Create Sensor
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id":"S1","status":"ACTIVE","roomId":"R10"}'

## 5. Add Sensor Reading
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/S1/readings \
-H "Content-Type: application/json" \
-d '{"value":25.5}'

## 6. Delete Room
curl -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/E1

# Testing Summary

##	            Test	                 ExpectedResult
1	            Discovery	             200 OK
2	            Create Room	             201 Created
3	            List Rooms	             200 OK
4	            Get Room	             200 OK
5	            Invalid Sensor	         422 Unprocessable Entity
6	            Active Sensor	         201 Created
7	            Maintenance Sensor	     201 Created
8	            List Sensors	         200 OK
9	            Filter Sensors	         200 OK
10	            Add Reading	             201 Created
11	            Get History	             200 OK
12	            Add Reading (Fail)	     403 Forbidden
13	            Delete Room (Fail)	     409 Conflict
14	            Create Empty Room	     201 Created
15	            Delete Room	             204 No Content

# Error Handling

## Status Code	                    Description
409 Conflict	                    Room contains sensors
422 Unprocessable Entity            Invalid room reference
403 Forbidden	                    Sensor in maintenance
500 Internal Server Error	        Unexpected errors

All responses return structured JSON without exposing internal stack traces.

# Logging

Logging is implemented using:

ContainerRequestFilter
ContainerResponseFilter

Logs include:

HTTP method
Request URI
Response status code

Logging is implemented as a cross-cutting concern using JAX-RS filters, enabling centralized monitoring without modifying each resource method.

# Report Answers
Part 1

Resource Lifecycle:
JAX-RS creates a new instance per request. This prevents shared state issues but requires careful synchronization of shared collections.

HATEOAS:
Hypermedia allows APIs to include navigation links in responses, making them self-discoverable and reducing reliance on documentation.

Part 2

IDs vs Full Objects:
Returning IDs reduces bandwidth, while full objects improve usability.

DELETE Idempotency:
DELETE is idempotent; repeated requests do not change system state.

Part 3

@Consumes Behavior:
Unsupported formats result in 415 Unsupported Media Type.

QueryParam vs Path:
Query parameters are more flexible for filtering.

Part 4

Sub-resource Locator:
Improves modularity by separating nested logic into dedicated classes.

Data Consistency:
Adding readings updates both history and current sensor value.

Part 5

422 vs 404:
422 is more accurate when the request is valid but contains invalid references.

Security Risks:
Stack traces expose internal system details.

Logging Filters:
Centralized logging avoids duplication and improves maintainability.
