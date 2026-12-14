package ma.ensa.registration.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="registrations",uniqueConstraints=@UniqueConstraint(columnNames={"student_id","course_id"}))
public class Registration {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="student_id",nullable=false) private Long studentId;
 @Column(name="course_id",nullable=false) private Long courseId;
 @Column(nullable=false) private String status;
 @Column(nullable=false) private LocalDateTime registeredAt;
 protected Registration(){}
 public Registration(Long s,Long c){studentId=s;courseId=c;status="CONFIRMED";registeredAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getStudentId(){return studentId;}
 public Long getCourseId(){return courseId;} public String getStatus(){return status;}
 public LocalDateTime getRegisteredAt(){return registeredAt;}
}
