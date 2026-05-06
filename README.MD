

				 TRAIN TICKETING SYSTEM (SPRING BOOT REST API)

INTRODUCTION AND GENERAL OVERVIEW

This application represents a comprehensive backend software solution (RESTful API) developed in Java for managing railway networks and booking train tickets. The primary goal of the system is to provide a robust interface through which users can search for complex routes and book tickets, while administrators can model the infrastructure (stations, trains, schedules) and manage exceptional situations (delays).

The application was built adhering to Object-Oriented Programming (OOP) principles, a layered architecture (Controller - Service - Repository), and REST standards for HTTP communication. Special emphasis was placed on data validation, preventing overbooking errors at the route-segment level, and an efficient algorithm for finding railway connections.

1.1. Core Functionalities Implemented
According to the requirements, the system covers the following functionalities:

Advanced Booking System (Requirement a): Allows ticket purchasing by implementing a dynamic algorithm that prevents overbooking by calculating available seats on each individual segment of the route, not just at the overall train level.

Automated Email Notifications (Requirements a and c): Integration with JavaMailSender to send booking confirmations to clients, as well as mass alerts to passengers in case of delays reported by administrators.

Route Search Engine (Requirement b): An algorithm capable of finding both direct routes between two stations and routes with one layover (transfer), taking into account the chronology of departure and arrival times.

Administration Module (Requirement c): Dedicated endpoints for defining the network topology (adding stations, trains, stops) and managing operations.

SYSTEM ARCHITECTURE AND TECHNOLOGIES USED

The system is built on the Spring ecosystem, chosen for its scalability, security, and ease of configuring Enterprise components.

Language: Java 21 - utilized for the latest language features and performance optimizations.

Core Framework: Spring Boot 3.2.x - facilitates the creation of production-grade "stand-alone" applications, minimizing the need for manual setup.

Data Persistence: Spring Data JPA and Hibernate. This abstraction allows interaction with the database directly through Java objects (ORM), automatically generating the necessary SQL queries.

Database: H2 Database (In-Memory). Chosen specifically for ease of testing and portability. The database is recreated at every startup, ideal for evaluating the project without external dependencies.

Utilities:

Lombok: Used to reduce boilerplate code (automatic generation of constructors, getters, setters).

Spring Boot Starter Mail: The official Spring module for orchestrating email delivery via SMTP.

Springdoc OpenAPI (Swagger): Automatically generates the interactive graphical interface for API testing.

The code architecture is strictly divided into three layers:

Presentation Layer (Controllers): Intercepts HTTP requests, parses data (DTOs), and returns formatted responses (JSON).

Business Layer (Services): This is where all the logical complexity resides. Services orchestrate validations, routing algorithms, and capacity calculations.

Persistence Layer (Repositories): Interfaces that extend JpaRepository, communicating directly with the database.

DATA MODEL (RELATIONAL ENTITIES)

The relational database was modeled to accurately reflect the physical reality of a railway network. Relationships between tables are managed via JPA annotations (ManyToOne, JoinColumn).

Station: Represents a geographical node. Contains a unique identifier and a name (which must be unique to prevent duplicates).

Train: The physical mobile resource. Besides the name/indicator (e.g., IR1921), it contains the critical "capacity" field. Capacity dictates the maximum number of passengers that can be on the train at the same time.

TrainStop (Schedules): This is the pivot entity that brings the system to life. It associates a train with a station at a specific time. Key fields include: arrivalTime, departureTime, and stopOrder. The order of the stop (stopOrder) is essential for the directional algorithm (a train moves from a station with a lower index to a station with a higher index).

Booking: Keeps the transaction history. It links a client (Name, Email, Number of tickets) to a specific Train and defines the journey segment (Departure Station and Arrival Station).

ALGORITHMS AND BUSINESS LOGIC

4.1. Segment-Based Overbooking Prevention (Overbooking Algorithm)
A standard implementation would simply check if 100 tickets were sold for a train with a 100-seat capacity. However, this approach is flawed in reality. If a train travels from A to B, then to C, passengers getting off at B free up seats for new passengers boarding from B to C.

The algorithm implemented in BookingService works as follows:

Retrieves the entire schedule of the specified train and builds a "map" of the station order.

Validates if the requested departure station comes before the arrival station in the train's schedule.

Iterates step-by-step through EACH SEGMENT of the desired journey (e.g., from Station 1 to Station 2, then from Station 2 to Station 3).

For each small segment, the system queries the database for all active bookings on that train. It checks if the station interval of existing bookings OVERLAPS with the current segment being verified.

Calculates the sum of tickets on that specific segment. If the maximum capacity is exceeded on any small fraction of the route, the transaction is rejected (Runtime Exception), guaranteeing ticket integrity.

4.2. Searching for Routes and Transfers
The algorithm in RouteService solves the connectivity problem (Requirement b). It does not use a classic graph algorithm like Dijkstra, because a railway network imposes very strict time constraints.

Phase 1: Direct Routes. The algorithm filters all departures from station A and all arrivals at station B. It looks for intersections where the train ID is identical, and the stopOrder for departure is less than the one for arrival.

Phase 2: Routes with a Layover (Transfer).

The algorithm identifies all stations where a train stops after leaving the desired departure station (A).

These become potential "Transfer Stations".

The system searches for a second train that departs from the transfer station and arrives at the final destination (B).

Temporal Validation: A strict isAfter() condition is applied using Java's LocalDateTime, ensuring that the connecting train leaves AFTER the first train has arrived at the transfer station, preventing the suggestion of physically impossible routes.

API DOCUMENTATION (INPUT / OUTPUT EXAMPLES)

The system exposes a REST architecture, consuming and producing data in application/json format. Below are the main endpoints detailed with practical examples.

--- 5.1. Administrator Functionalities (/api/admin) ---

A. Create a Station

Endpoint: POST /api/admin/stations?name={station_name}

Description: Adds a new physical node to the network.

Input Example (Query Param): name = Cluj-Napoca

Output Example (200 OK):
{
"id": 1,
"name": "Cluj-Napoca"
}

B. Create a Train

Endpoint: POST /api/admin/trains?name={name}&capacity={number}

Description: Registers a new train with a fixed seating capacity.

Input Example (Query Param): name = IR1921 , capacity = 100

Output Example (200 OK):
{
"id": 1,
"name": "IR1921",
"capacity": 100
}

C. Define Schedule / Route (Train Stops)

Endpoint: POST /api/admin/stops

Description: Links a train to a station at a specific date and time, establishing the traversal order.

Input Example (Form/Query Data):

trainId = 1

stationId = 2

arrival = 2026-05-10T14:00:00

departure = 2026-05-10T14:15:00

order = 2

Output Example (200 OK):
{
"id": 1,
"train": { "id": 1, "name": "IR1921", "capacity": 100 },
"station": { "id": 2, "name": "Brasov" },
"arrivalTime": "2026-05-10T14:00:00",
"departureTime": "2026-05-10T14:15:00",
"stopOrder": 2
}

D. Report Delays (Email Notification)

Endpoint: POST /api/admin/delays?trainId={id}&delayMinutes={minutes}

Description: The administrator reports a delay. The system extracts all clients who have future bookings on that train and sends asynchronous email notifications.

Output Example (200 OK):
Text: "All clients of the train have been notified of the 45-minute delay."

--- 5.2. Client Functionalities (/api/routes and /api/bookings) ---

A. Search Routes (Direct and with Transfer)

Endpoint: GET /api/routes/search?from={departure_station_id}&to={arrival_station_id}

Description: Searches and returns all possible connections, packaged in a clearly structured DTO (Data Transfer Object).

Output Example (200 OK):
[
{
"type": "DIRECT",
"trainDetails": "Train IR1921",
"transferDetails": "N/A",
"departureTime": "2026-05-10T08:00:00",
"arrivalTime": "2026-05-10T17:00:00"
},
{
"type": "CU ESCALA",
"trainDetails": "First train: R300 -> Brasov",
"transferDetails": "Transfer to: IR1500",
"departureTime": "2026-05-10T09:30:00",
"arrivalTime": "2026-05-10T18:45:00"
}
]

B. Book Tickets (Overbooking Prevention & Email Confirmation)

Endpoint: POST /api/bookings/book

Description: Initiates the transactional process. Algorithmically checks segment availability and, if successful, sends a confirmation email to the client.

Input Example (JSON Body):
{
"customerName": "John Doe",
"customerEmail": "john.doe@example.com",
"trainId": 1,
"departureStationId": 1,
"arrivalStationId": 2,
"numberOfTickets": 3
}

Success Output Example (200 OK):
{
"id": 1,
"customerName": "John Doe",
"customerEmail": "john.doe@example.com",
"train": { "id": 1, "name": "IR1921", "capacity": 100 },
"departureStation": { "id": 1, "name": "Cluj-Napoca" },
"arrivalStation": { "id": 2, "name": "Brasov" },
"numberOfTickets": 3
}

Overbooking Error Output Example (400 Bad Request):
Text: "Overbooking! Not enough seats available on the segment between stops 1 and 2. Requested seats: 5, Available seats: 2."

SETUP AND RUN INSTRUCTIONS

To run the application locally and test its functionalities, the following prerequisites are required:

Java Development Kit (JDK) 21

Maven (for dependency management)

Running Steps:

Clone or download the source code repository.

Navigate to the main project directory (where the pom.xml file is located).

To compile and download dependencies, run the command: mvn clean install

To start the Spring Boot server, run: mvn spring-boot:run (or start the main class from your IDE).

The application will start on port 8080. The H2 database will run in-memory and initialize clean on every restart.

API Testing (Graphical Interface):
The system includes OpenAPI (Swagger). Once the server is running, you do not need external tools like Postman. You can access the interactive testing interface by opening a browser at:
http://localhost:8080/swagger-ui/index.html

From here, HTTP requests can be made directly to add test data to the system and verify the business logic.

--------------------------------------------------------------------------------

PROBLEM 2 (OPTIONAL): DYNAMIC LOYALTY ENGINE & MODULAR PRICING

--------------------------------------------------------------------------------

1. PROBLEM DEFINITION
   Frequent users of the railway network are not rewarded for their recurrence. The lack of a fidelity system leads to poor customer retention and reduced long-term revenue. Additionally, a dynamic pricing model based on travel distance is required to support this discount system.

2. SUGGESTED SOLUTION
   I designed and implemented a "Dynamic Loyalty Engine" paired with a distance-based pricing calculator. Instead of a static discount, the system tracks the number of trips a customer makes within the current calendar month and assigns them a Tier:
- Standard Tier: 0 - 4 trips (0% discount)
- Bronze Tier: 5 - 9 trips (5% discount)
- Silver Tier: 10 - 14 trips (15% discount)
- Gold Tier: 15+ trips (35% discount)

The Core Feature ("The Catch"): To increase customer retention, the system features a "Single-Step Demotion" algorithm. At the beginning of a new month, the trips counter resets. However, if a user fails to reach their current tier's quota in the new month, they do not drop back to zero (Standard). They only drop ONE tier level, acting as a psychological safety net.

3. PROGRAMMATIC IMPLEMENTATION
   The implementation avoids polluting the core logic and uses a dedicated modular approach (Clean Architecture):
- "LoyaltyStatus" (Entity): Stores the customer's email, current tier, trips this month, and the date of the last reset.
- "FidelityService" (Service): Contains the complex time-based logic. It uses Lazy-Evaluation: it doesn't run a heavy scheduled job at midnight on the 1st of the month. Instead, it checks if a month has passed only when the user interacts with the system again, saving server resources.
- "PriceCalculatorService" (Service): A dedicated financial module responsible for computing ticket costs. To adhere to the Single Responsibility Principle, this service calculates the gross price based on the distance traveled (number of station segments) and then applies the dynamic discount retrieved from the loyalty engine.
- "BookingService" Integration: Acts as an orchestrator. It fetches the discount rate from the FidelityService, delegates the math to the PriceCalculatorService to get the exact final price, saves the transaction (including the specific finalPrice field), and sends a detailed email receipt to the user.

--------------------------------------------------------------------------------