package ma.ensa.academic.entity;
import jakarta.persistence.*;
@Entity @Table(name="students")
public class Student {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String firstName;
 @Column(nullable=false) private String lastName;
 @Column(nullable=false, unique=true) private String email;
 protected Student() {}
 public Student(String f,String l,String e){firstName=f;lastName=l;email=e;}
 public Long getId(){return id;} public String getFirstName(){return firstName;}
 public String getLastName(){return lastName;} public String getEmail(){return email;}
}
