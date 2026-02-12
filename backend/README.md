Solvei8 Backend Developer Internship Assignment

This project was built as part of the Solvei8 Backend Developer Internship technical assessment.  
It implements a backend system for ingesting and analyzing factory machine events in real time.

The application is designed to handle high volumes of incoming machine data, remove duplicate records, and provide meaningful production statistics through REST APIs.

--------------------------------------------------

Tech Stack

Java 17  
Spring Boot 3  
Spring Data JPA  
H2 In-Memory Database  
JUnit 5  

--------------------------------------------------

Event Ingestion API

POST /events/batch

This API accepts a batch of machine events sent from production lines.  
Each event includes the machine ID, event time, duration, and defect count.

The system applies the following rules:

- durationMs must be between 0 and 6 hours  
- eventTime cannot be more than 15 minutes in the future  
- duplicate events are detected using eventId and payload hash  
- if a newer version of an event is received, it replaces the old one  
- all operations are thread safe to support concurrent requests  

This ensures that the system works reliably even when many machines send data at the same time.

--------------------------------------------------

Machine Statistics API

GET /stats?machineId=...&start=...&end=...

This API returns statistics for a specific machine within a given time range.

It provides:
- total number of events  
- total defect count  
- defect rate  
- overall machine health status  

These values help evaluate how well a machine is performing.

--------------------------------------------------

Top Defect Lines API

GET /stats/top-defect-lines?from=...&to=...&limit=10

This API identifies the machines that are producing the most defects in a given time window.

For each machine, it returns:
- machine ID  
- total defects  
- number of events  
- defect percentage  

The list is sorted so that the machines with the highest defect rate appear first.

--------------------------------------------------

Automated Testing

The application includes JUnit 5 test cases that verify:

- duplicate handling  
- update logic  
- validation rules  
- time range filtering  
- thread safety  

All tests pass successfully.

Tests run: 9  
Failures: 0  
Errors: 0  

--------------------------------------------------

How to Run

Start the application:

mvn spring-boot:run  

Open the H2 database console in the browser:

http://localhost:8080/h2  

Use this JDBC URL:

jdbc:h2:mem:testdb  

--------------------------------------------------

Sample API Requests

POST http://localhost:8080/events/batch

```json
[
  {
    "eventId": "E100",
    "machineId": "M1",
    "eventTime": "2026-01-12T07:30:00Z",
    "durationMs": 1000,
    "defectCount": 5
  }
]
Get machine stats:

GET /stats?machineId=M1&start=2026-01-12T00:00:00Z&end=2026-01-12T23:59:59Z

Get top defect lines:

GET /stats/top-defect-lines?from=2026-01-12T00:00:00Z&to=2026-01-12T23:59:59Z&limit=10

Author

Sandrapati Alexander
Backend Developer Internship Applicant