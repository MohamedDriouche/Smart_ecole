package ma.ensa.academic.service;
import ma.ensa.academic.dto.*;
import ma.ensa.academic.entity.*;
import ma.ensa.academic.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service
public class AcademicService {
 private final StudentRepository students; private final CourseRepository courses;
 private final CoursePrerequisiteRepository prerequisites; private final GradeRepository grades;
 public AcademicService(StudentRepository s,CourseRepository c,CoursePrerequisiteRepository p,GradeRepository g){
  students=s;courses=c;prerequisites=p;grades=g;
 }
 public Student createStudent(StudentRequest r){return students.save(new Student(r.firstName(),r.lastName(),r.email()));}
 public List<Student> students(){return students.findAll();}
 public Student student(Long id){return students.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"STUDENT_NOT_FOUND"));}
 public Course createCourse(CourseRequest r){return courses.save(new Course(r.code(),r.title(),r.capacity()));}
 public List<Course> courses(){return courses.findAll();}
 public Course course(Long id){return courses.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"COURSE_NOT_FOUND"));}
 public CoursePrerequisite addPrerequisite(Long c,Long p){
  course(c);course(p);
  if(c.equals(p)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A course cannot be its own prerequisite");
  if(prerequisites.existsByCourseIdAndPrerequisiteCourseId(c,p)) throw new ResponseStatusException(HttpStatus.CONFLICT,"PREREQUISITE_ALREADY_EXISTS");
  return prerequisites.save(new CoursePrerequisite(c,p));
 }
 public Grade addGrade(Long studentId,GradeRequest r){
  student(studentId);course(r.courseId());
  if(grades.findByStudentIdAndCourseId(studentId,r.courseId()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"GRADE_ALREADY_EXISTS");
  return grades.save(new Grade(studentId,r.courseId(),r.value()));
 }
 public EligibilityResponse eligibility(Long s,Long c){
  student(s);course(c);
  List<String> errors=new ArrayList<>();
  for(CoursePrerequisite p:prerequisites.findByCourseId(c)){
   Grade g=grades.findByStudentIdAndCourseId(s,p.getPrerequisiteCourseId()).orElse(null);
   if(g==null) errors.add("Missing grade for prerequisite course "+p.getPrerequisiteCourseId());
   else if(g.getValue()<10.0) errors.add("Prerequisite course "+p.getPrerequisiteCourseId()+" not validated: "+g.getValue()+"/20");
  }
  return new EligibilityResponse(s,c,errors.isEmpty(),errors);
 }
}
