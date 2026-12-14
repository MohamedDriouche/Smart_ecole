package ma.ensa.academic.entity;
import jakarta.persistence.*;
@Entity @Table(name="courses")
public class Course {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String code;
 @Column(nullable=false) private String title;
 @Column(nullable=false) private Integer capacity;
 protected Course() {}
 public Course(String c,String t,Integer n){code=c;title=t;capacity=n;}
 public Long getId(){return id;} public String getCode(){return code;}
 public String getTitle(){return title;} public Integer getCapacity(){return capacity;}
}
