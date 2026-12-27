# Smart Healthcare & Doctor Appointment System




## Tech Stack

* Java
* Spring Boot & Spring MVC
* Spring Data JPA & Hibernate
* MySQL
* HTML5, CSS3, JavaScript
* Bootstrap 5

## Features

* Doctor search and specialty-based filtering
* Patient registration and management
* Appointment booking and status management
* Dynamic date and time-slot selection
* Double-booking prevention
* Global exception handling with `@ControllerAdvice`
* JPA entity relationships between Doctor, Patient and Appointment
* MySQL database with optimized queries and relationships
* Responsive and interactive frontend

## Project Structure

* `controller` - Handles HTTP requests
* `service` - Contains business logic
* `repository` - Database operations using Spring Data JPA
* `entity` - JPA entities and relationships
* `dto` - Request/response data objects
* `exception` - Custom exceptions and global exception handling
* `static` - HTML, CSS and JavaScript frontend

## Database

The application uses MySQL with relational mappings and foreign-key constraints to maintain data integrity between doctors, patients, and appointments.

## How to Run

1. Clone the repository.
2. Configure your MySQL database in `application.properties`.
3. Update the database username and password.
4. Run the Spring Boot application using Maven.
5. Open the application in your browser.

## Purpose

This project demonstrates practical experience in full-stack Java development, Spring Boot, REST/MVC architecture, JPA/Hibernate, MySQL database design, exception handling, validation, and responsive web development.
