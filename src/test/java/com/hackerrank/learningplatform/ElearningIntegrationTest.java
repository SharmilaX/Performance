package com.hackerrank.learningplatform;

import com.hackerrank.learningplatform.model.Course;
import com.hackerrank.learningplatform.model.CourseSchedule;
import com.hackerrank.learningplatform.model.Student;
import com.hackerrank.learningplatform.repository.CourseRepository;
import com.hackerrank.learningplatform.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class ElearningIntegrationTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Student student1, student2, student3, student4;
    private Course courseA, courseB, courseC, courseD;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        courseRepository.deleteAll();

        // Setup Students
        student1 = new Student("Alice", "alice@example.com", true);
        student2 = new Student("Bob", "bob@example.com", true);
        student3 = new Student("Charlie", "charlie@example.com", false);
        student4 = new Student("David", "david@example.com", true);

        // Persist students to trigger @PrePersist for enrollmentDate
        student1 = studentRepository.save(student1);
        student2 = studentRepository.save(student2);
        student3 = studentRepository.save(student3);
        student4 = studentRepository.save(student4);

        // Setup Courses with @Embeddable CourseSchedule
        CourseSchedule schedule1 = new CourseSchedule(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));
        CourseSchedule schedule2 = new CourseSchedule(DayOfWeek.WEDNESDAY, LocalTime.of(11, 0), LocalTime.of(12, 0));
        CourseSchedule schedule3 = new CourseSchedule(DayOfWeek.FRIDAY, LocalTime.of(14, 0), LocalTime.of(15, 0));
        CourseSchedule schedule4 = new CourseSchedule(DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));

        courseA = new Course("Math 101", "Introduction to Calculus", true, schedule1);
        courseB = new Course("Physics 201", "Classical Mechanics", true, schedule2);
        courseC = new Course("Chemistry 301", "Organic Chemistry", true, schedule3);
        courseD = new Course("History 101", "World History", false, schedule4);

        courseA = courseRepository.save(courseA);
        courseB = courseRepository.save(courseB);
        courseC = courseRepository.save(courseC);
        courseD = courseRepository.save(courseD);

        // Test @ManyToMany relationship
        // Add courses to students
        student1.getCourses().add(courseA);
        student1.getCourses().add(courseB);
        
        student2.getCourses().add(courseA);
        student2.getCourses().add(courseB);
        student2.getCourses().add(courseC);
        
        student3.getCourses().add(courseA);
        
        // Add students to courses (bidirectional relationship)
        courseA.getStudents().add(student1);
        courseA.getStudents().add(student2);
        courseA.getStudents().add(student3);
        
        courseB.getStudents().add(student1);
        courseB.getStudents().add(student2);
        
        courseC.getStudents().add(student2);

        // Save all entities
        studentRepository.save(student1);
        studentRepository.save(student2);
        studentRepository.save(student3);
        studentRepository.save(student4);
        
        courseRepository.save(courseA);
        courseRepository.save(courseB);
        courseRepository.save(courseC);
    }

    // Test 1: @PrePersist Lifecycle Callback
    @Test
    void testPrePersistEnrollmentDate() {
        Optional<Student> foundStudent = studentRepository.findById(student1.getId());
        assertThat(foundStudent).isPresent();
        assertThat(foundStudent.get().getEnrollmentDate()).isEqualTo(LocalDate.now());
        System.out.println("TEST: Student " + foundStudent.get().getName() + " enrollment date: " + foundStudent.get().getEnrollmentDate());
    }

    // Test 2: @ManyToMany Relationship
    @Test
    void testManyToManyRelationship() {
        Optional<Student> foundStudent1 = studentRepository.findById(student1.getId());
        assertThat(foundStudent1).isPresent();
        
        int student1CourseCount = foundStudent1.get().getCourses().size();
        assertThat(student1CourseCount).isEqualTo(2);
        assertThat(foundStudent1.get().getCourses()).extracting(Course::getTitle)
                .containsExactlyInAnyOrder("Math 101", "Physics 201");

        Optional<Course> foundCourseA = courseRepository.findById(courseA.getId());
        assertThat(foundCourseA).isPresent();
        int courseAStudentCount = foundCourseA.get().getStudents().size();
        assertThat(courseAStudentCount).isEqualTo(3); // Alice, Bob, Charlie
        assertThat(foundCourseA.get().getStudents()).extracting(Student::getName)
                .containsExactlyInAnyOrder("Alice", "Bob", "Charlie");
    }

    // Test 3: @Embeddable CourseSchedule
    @Test
    void testEmbeddableCourseSchedule() {
        Optional<Course> foundCourseA = courseRepository.findById(courseA.getId());
        assertThat(foundCourseA).isPresent();
        Course course = foundCourseA.get();
        assertThat(course.getSchedule()).isNotNull();
        assertThat(course.getSchedule().getDay()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(course.getSchedule().getStartTime()).isEqualTo(LocalTime.of(9, 0));
        assertThat(course.getSchedule().getEndTime()).isEqualTo(LocalTime.of(10, 0));
    }

    // Test 4: Custom Repository Method - Active Students with N+ Courses
    @Test
    void testFindActiveStudentsEnrolledInAtLeastNCourses_twoCourses() {
        List<Student> students = studentRepository.findActiveStudentsWithMinCourses(2);
        assertThat(students).hasSize(2);
        assertThat(students).extracting(Student::getName)
                .containsExactlyInAnyOrder("Alice", "Bob");
    }

    @Test
    void testFindActiveStudentsEnrolledInAtLeastNCourses_threeCourses() {
        List<Student> students = studentRepository.findActiveStudentsWithMinCourses(3);
        assertThat(students).hasSize(1);
        assertThat(students).extracting(Student::getName)
                .containsExactlyInAnyOrder("Bob");
    }

    @Test
    void testFindActiveStudentsEnrolledInAtLeastNCourses_zeroCourses() {
        List<Student> students = studentRepository.findActiveStudentsWithMinCourses(0);
        // Should include Alice (2), Bob (3), David (0) - all active
        assertThat(students).hasSize(3);
        assertThat(students).extracting(Student::getName)
                .containsExactlyInAnyOrder("Alice", "Bob", "David");
    }

    @Test
    void testFindActiveStudentsEnrolledInAtLeastNCourses_noMatch() {
        List<Student> students = studentRepository.findActiveStudentsWithMinCourses(5);
        assertThat(students).isEmpty();
    }

    @Test
    void testFindActiveStudentsEnrolledInAtLeastNCourses_inactiveStudentExcluded() {
        // Charlie is enrolled in 1 course but is inactive. Should not be returned.
        List<Student> students = studentRepository.findActiveStudentsWithMinCourses(1);
        assertThat(students).doesNotContain(student3);
        assertThat(students).extracting(Student::getName)
                .containsExactlyInAnyOrder("Alice", "Bob"); // Alice (2), Bob (3)
    }
}