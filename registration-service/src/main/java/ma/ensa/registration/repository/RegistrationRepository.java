package ma.ensa.registration.repository;
import ma.ensa.registration.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationRepository extends JpaRepository<Registration,Long>
{
 boolean existsByStudentIdAndCourseId(Long studentId,Long courseId);
 long countByCourseIdAndStatus(Long courseId,String status);
}
