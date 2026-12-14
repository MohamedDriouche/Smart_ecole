package ma.ensa.academic.entity;
import jakarta.persistence.*;
@Entity @Table(name="course_prerequisites", uniqueConstraints=@UniqueConstraint(columnNames={"course_id","prerequisite_course_id"}))
public class CoursePrerequisite {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="course_id",nullable=false) private Long courseId;
 @Column(name="prerequisite_course_id",nullable=false) private Long prerequisiteCourseId;
 protected CoursePrerequisite(){}
 public CoursePrerequisite(Long c,Long p){courseId=c;prerequisiteCourseId=p;}
 public Long getId(){return id;} public Long getCourseId(){return courseId;}
 public Long getPrerequisiteCourseId(){return prerequisiteCourseId;}
}
