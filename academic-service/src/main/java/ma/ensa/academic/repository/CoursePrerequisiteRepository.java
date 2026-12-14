package ma.ensa.academic.repository;
import ma.ensa.academic.entity.CoursePrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CoursePrerequisiteRepository extends JpaRepository<CoursePrerequisite,Long> { java.util.List<CoursePrerequisite> findByCourseId(Long courseId); boolean existsByCourseIdAndPrerequisiteCourseId(Long courseId, Long prerequisiteCourseId); }
