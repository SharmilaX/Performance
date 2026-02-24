## Environment:
- Java version: 17
- Maven version: 3.*
- Spring Boot version: 3.0.6

## Read-Only Files:
- src/test/*


## Requirements:

Enhance the microservice with monitoring capabilities, providing insights into its state and details. This will be achieved by leveraging Spring Boot Actuator.

1. Defining custom endpoints

We can define custom points in the actuator app. Define one such endpoint `/actuator/customendpoint` so that corresponding tests are passed.

2. Custom health indicators

Spring Boot Actuator allows us to define custom health indicators in which we can perform complex logic to determine if our application health is good or bad. Define a simple health indicator `ApplicationHealthIndicator` so that corresponding tests are passed.

3. Singleton scope beans

We can define a service class with the scope of Singleton, so that only one instance of the classes is created by the spring IOC.

## Commands
- run:
```bash
mvn clean package; java -jar target/project_jar-1.0.jar
```
- install:
```bash
mvn clean install
```
- test:
```bash
mvn clean test
```
---------------------------------------------------
2 Elearning

# Spring Boot: E-Learning Platform

Implement an e-learning platform using Spring Boot and JPA. This system manages students, courses, and their enrollments with proper database relationships and business logic.

## Environment
- Java version: 21
- Maven version: 3.*
- Spring Boot version: 3.4.6

## Read-Only Files
- `src/test/*`

## Commands
- run:
```bash
mvn clean spring-boot:run
```
- install:
```bash
mvn clean install -DskipTests
```
- test:
```bash
mvn clean test
```

## Project Description

The platform allows:
- Students to enroll in multiple courses
- Courses to have multiple students
- Tracking of course schedules with day and time information
- Automatic enrollment date tracking
- Querying active students based on course enrollment count

## Requirements

You are provided with incomplete models and a repository. You are required to implement them based on the following constraints:

1. Entity Relationships (@ManyToMany)
   - Implement a bidirectional Many-to-Many relationship between `Student` and `Course` entities
   - Use a join table named `student_course` to manage the relationship
   - Ensure both sides of the relationship are properly managed

2. Embeddable Entity (@Embeddable)
   - Create a `CourseSchedule` embeddable entity with:
      - `day` (DayOfWeek)
      - `startTime` (LocalTime) 
      - `endTime` (LocalTime)
   - Embed this schedule into the `Course` entity

3. Custom Repository Method
   - Implement a repository method to find active students enrolled in at least N courses
   - The method should:
      - Only return active students (`isActive = true`)
      - Count the number of courses each student is enrolled in
      - Return students with course count >= specified minimum
      - Use JPQL query with `@Query` annotation

4. Lifecycle Callback (@PrePersist)
   - Automatically set the `enrollmentDate` when a new `Student` is created
   - Use `@PrePersist` lifecycle callback to set the date to the current date

## Notes
- The `day` field in CourseSchedule must be renamed to `day_of_week` in the database to avoid H2 reserved keyword conflicts
- Use appropriate cascade types for the @ManyToMany relationship to ensure proper entity management
