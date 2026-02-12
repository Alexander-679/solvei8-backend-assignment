Performance Benchmark

The backend was tested to verify that it can handle concurrent requests and high-volume data ingestion without creating duplicate records.

--------------------------------------------------

Concurrency Test

To simulate real factory conditions, 10 threads were used to send the same event at the same time.

The result was:

- Only one record was stored in the database  
- All other duplicate requests were ignored  
- Database constraints and service-level logic worked together to keep the data consistent  

This confirms that the system can safely process multiple requests in parallel.

--------------------------------------------------

Test Evidence

A JUnit test named:

concurrentIngestionIsSafe()

was used to validate this behavior.

Test results:

Tests run: 9  
Failures: 0  
Errors: 0  

--------------------------------------------------

System Guarantees

The system ensures:

- No duplicate records are stored  
- Event ingestion is thread safe  
- Updates to existing events are atomic  
