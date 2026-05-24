package springboot.ex01.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import springboot.ex01.exception.AccessDeniedException;
import springboot.ex01.exception.ResourceNotFoundException;
import springboot.ex01.model.LessonVideo;
import springboot.ex01.repository.LessonVideoRepository;

@Service
public class LessonService {

    @Autowired
    private LessonVideoRepository lessonVideoRepository;

    public String watchLesson(Long lessonId, String username) {
        LessonVideo video = lessonVideoRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson with ID " + lessonId + " not found."));

        if (video.getIsFree() == null || !video.getIsFree()) {
            // Mock purchase logic: for demonstration, if username starts with "unpaid", they haven't purchased it.
            if (username != null && username.startsWith("unpaid")) {
                throw new AccessDeniedException("You have not purchased this course yet.");
            }
        }

        return video.getVideoUrl();
    }
}

