package com.hackerrank.learningplatform.service;

import com.hackerrank.learningplatform.model.Course;
import com.hackerrank.learningplatform.model.CourseSchedule;
import com.hackerrank.learningplatform.model.Student;
import com.hackerrank.learningplatform.repository.CourseRepository;
import com.hackerrank.learningplatform.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class ElearningService {

	private final StudentRepository studentRepository;
	private final CourseRepository courseRepository;

	@Autowired
	public ElearningService(StudentRepository studentRepository, CourseRepository courseRepository) {
		this.studentRepository = studentRepository;
		this.courseRepository = courseRepository;
	}

	@Transactional
	public Student registerStudent(String name, String email) {
		Student student = new Student(name, email, true);
		return studentRepository.save(student);
	}

	@Transactional
	public Course createCourse(String title, String description, boolean isActive, DayOfWeek day, String startTime,
			String endTime) {
		CourseSchedule schedule = new CourseSchedule(day, LocalTime.parse(startTime), LocalTime.parse(endTime));
		Course course = new Course(title, description, isActive, schedule);
		return courseRepository.save(course);
	}

	@Transactional
	public Optional<Student> enrollStudentInCourse(Long studentId, Long courseId) {
		Optional<Student> studentOpt = studentRepository.findById(studentId);
		Optional<Course> courseOpt = courseRepository.findById(courseId);

		if (studentOpt.isPresent() && courseOpt.isPresent()) {
			Student student = studentOpt.get();
			Course course = courseOpt.get();

			// Add course to student
			student.getCourses().add(course);
			// Add student to course
			course.getStudents().add(student);

			// Save both entities
			studentRepository.save(student);
			courseRepository.save(course);

			return Optional.of(student);
		}

		return Optional.empty();
	}

	public List<Student> getAllStudents() {
		return studentRepository.findAll();
	}

	public Optional<Student> getStudentById(Long id) {
		return studentRepository.findById(id);
	}

	public List<Course> getAllCourses() {
		return courseRepository.findAll();
	}

	public List<Student> findActiveStudentsEnrolledInAtLeastNCourses(int minCourses) {
		return studentRepository.findActiveStudentsWithMinCourses(minCourses);
	}
//-----------
	public Student saveStudent(Student student) {
		return studentRepository.save(student);
	}

	public List<Student> getActiveStudents(int minCourses) {
		return studentRepository.findActiveStudentsWithMinCourses(minCourses);
	}
}