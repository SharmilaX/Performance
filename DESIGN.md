# E-Learning Platform - Design Document

## Overview
This document maps each requirement from README.md to the specific code block that implements it.

---

## Requirement 1: @ManyToMany Relationship

**Requirement:** Implement a bidirectional Many-to-Many relationship between `Student` and `Course` entities using a join table named `student_course`.

### Implementation:

#### Student.java (lines 18-21)
```java
@ManyToMany
@JoinTable(name = "student_course", joinColumns = @JoinColumn(name = "student_id"), 
inverseJoinColumns = @JoinColumn(name = "course_id"))
private Set<Course> courses = new HashSet<>();
```

#### Course.java (lines 20-21)
```java
@ManyToMany(mappedBy = "courses")
private Set<Student> students = new HashSet<>();
```

---

## Requirement 2: @Embeddable Entity

**Requirement:** Create a `CourseSchedule` embeddable entity with `day` (DayOfWeek), `startTime` (LocalTime), and `endTime` (LocalTime). Embed this into the `Course` entity.

### Implementation:

#### CourseSchedule.java (lines 9-16)
```java
@Embeddable
public class CourseSchedule {
  
    @Column(name = "day_of_week")
    private DayOfWeek day;
    private LocalTime startTime;
    private LocalTime endTime;
    // ... constructors and getters/setters
}
```

#### Course.java (lines 17-18)
```java
@Embedded
private CourseSchedule schedule;
```

---

## Requirement 3: Custom Repository Method

**Requirement:** Implement a repository method to find active students enrolled in at least N courses using JPQL query with `@Query` annotation.

### Implementation:

#### StudentRepository.java (lines 15-16)
```java
@Query("SELECT s FROM Student s WHERE s.isActive = true AND SIZE(s.courses) >= :minCourses")
List<Student> findActiveStudentsWithMinCourses(@Param("minCourses") int minCourses);
```

---

## Requirement 4: @PrePersist Lifecycle Callback

**Requirement:** Automatically set the `enrollmentDate` when a new `Student` is created using `@PrePersist` lifecycle callback.

### Implementation:

#### Student.java (lines 23-26)
```java
@PrePersist
public void prePersist() {
    this.enrollmentDate = LocalDate.now();
}
```

---

## Summary Table

| Requirement | File | Line(s) | Code Block |
|-------------|------|---------|------------|
| @ManyToMany (Student side) | Student.java | 18-21 | `@JoinTable(name = "student_course")` |
| @ManyToMany (Course side) | Course.java | 20-21 | `@ManyToMany(mappedBy = "courses")` |
| @Embeddable | CourseSchedule.java | 9 | `@Embeddable` |
| Embed CourseSchedule | Course.java | 17-18 | `@Embedded` |
| Column mapping | CourseSchedule.java | 13-14 | `@Column(name = "day_of_week")` |
| Custom Repository | StudentRepository.java | 15-16 | `@Query("SELECT s FROM Student...")` |
| @PrePersist | Student.java | 23-26 | `@PrePersist` + `LocalDate.now()` |

---

## Test Results

All tests pass:
```
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
