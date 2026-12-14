package ma.ensa.academic.repository;
import ma.ensa.academic.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StudentRepository extends JpaRepository<Student,Long> {  }
