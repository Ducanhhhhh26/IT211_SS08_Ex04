package springboot.ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex01.model.LessonVideo;

public interface LessonVideoRepository extends JpaRepository<LessonVideo, Long> {
}

