package ma.ensa.academic.repository;
import ma.ensa.academic.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
public interface GradeRepository extends JpaRepository<Grade,Long> { java.util.Optional<Grade> findByStudentIdAndCourseId(Long studentId, Long courseId); }
