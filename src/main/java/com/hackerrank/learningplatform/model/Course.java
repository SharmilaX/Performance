package com.hackerrank.learningplatform.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Course {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String title;
	private String description;
	private boolean isActive;

	@Embedded
	private CourseSchedule schedule;

	@ManyToMany(mappedBy = "courses")
	private Set<Student> students = new HashSet<>();

	public Course() {
	}

	public Course(String title, String description, boolean isActive, CourseSchedule schedule) {
		this.title = title;
		this.description = description;
		this.isActive = isActive;
		this.schedule = schedule;
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean active) {
		isActive = active;
	}

	public CourseSchedule getSchedule() {
		return schedule;
	}

	public void setSchedule(CourseSchedule schedule) {
		this.schedule = schedule;
	}

	public Set<Student> getStudents() {
		return students;
	}

	public void setStudents(Set<Student> students) {
		this.students = students;
	}

	public void addStudent(Student student) {
		this.students.add(student);
		student.getCourses().add(this);
	}

	public void removeStudent(Student student) {
		this.students.remove(student);
		student.getCourses().remove(this);
	}

	@Override
	public String toString() {
		return "Course{" + "id=" + id + ", title='" + title + '\'' + ", description='" + description + '\''
				+ ", isActive=" + isActive + ", schedule=" + schedule + '}';
	}
}