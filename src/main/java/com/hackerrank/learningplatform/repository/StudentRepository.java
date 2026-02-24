package com.hackerrank.learningplatform.repository;

import com.hackerrank.learningplatform.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
	List<Student> findByIsActiveTrue();

	@Query("SELECT s FROM Student s WHERE s.isActive = true AND SIZE(s.courses) >= :minCourses")
	List<Student> findActiveStudentsWithMinCourses(@Param("minCourses") int minCourses);

	// Your code here
	// TODO: Replace this implementation with proper @Query annotation
//	default List<Student> findActiveStudentsWithMinCourses(int minCourses) {
//		// Implementation - You should replace this with proper @Query
//		return List.of();
//	}
}
