package springboot.ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex01.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}

