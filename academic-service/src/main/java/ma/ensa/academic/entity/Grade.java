package ma.ensa.academic.entity;
import jakarta.persistence.*;
@Entity @Table(name="grades", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","course_id"}))
public class Grade {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="student_id",nullable=false) private Long studentId;
 @Column(name="course_id",nullable=false) private Long courseId;
 @Column(nullable=false) private Double value;
 protected Grade(){}
 public Grade(Long s,Long c,Double v){studentId=s;courseId=c;value=v;}
 public Long getId(){return id;} public Long getStudentId(){return studentId;}
 public Long getCourseId(){return courseId;} public Double getValue(){return value;}
}
