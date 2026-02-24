package com.hackerrank.learningplatform.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hackerrank.learningplatform.model.Student;
import com.hackerrank.learningplatform.service.ElearningService;

@RestController
@RequestMapping("/students")
public class HomeController {
	@GetMapping("/")
	public String getRoot() {
		return "Backend works";
	}

	private final ElearningService elearningService;

	public HomeController(ElearningService elearningService) {
		this.elearningService = elearningService;
	}

	@PostMapping
	public Student createStudent(@RequestBody Student student) {
		return elearningService.saveStudent(student);
	}

	@GetMapping("/active/{minCourses}")
	public List<Student> getActiveStudents(@PathVariable int minCourses) {
		return elearningService.getActiveStudents(minCourses);
	}
}