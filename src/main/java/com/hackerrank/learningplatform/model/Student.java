package com.hackerrank.learningplatform.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Student {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private String email;
	private boolean isActive;
	private LocalDate enrollmentDate;

	@ManyToMany
	@JoinTable(name = "student_course", joinColumns = @JoinColumn(name = "student_id"), 
	inverseJoinColumns = @JoinColumn(name = "course_id"))
	private Set<Course> courses = new HashSet<>();

	@PrePersist
	public void prePersist() {
		this.enrollmentDate = LocalDate.now();
	}

	public Student() {
	}

	public Student(String name, String email, boolean isActive) {
		this.name = name;
		this.email = email;
		this.isActive = isActive;
	}

	// Your code here
	protected void onCreate() {
		// Your code here
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean active) {
		isActive = active;
	}

	public LocalDate getEnrollmentDate() {
		return enrollmentDate;
	}

	public Set<Course> getCourses() {
		return courses;
	}

	public void setCourses(Set<Course> courses) {
		this.courses = courses;
	}

	public void enrollInCourse(Course course) {
		this.courses.add(course);
		course.getStudents().add(this);
	}

	public void unenrollFromCourse(Course course) {
		this.courses.remove(course);
		course.getStudents().remove(this);
	}

	@Override
	public String toString() {
		return "Student{" + "id=" + id + ", name='" + name + '\'' + ", email='" + email + '\'' + ", isActive="
				+ isActive + ", enrollmentDate=" + enrollmentDate + '}';
	}
}