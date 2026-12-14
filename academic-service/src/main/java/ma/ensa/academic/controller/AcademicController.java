package ma.ensa.academic.controller;
import jakarta.validation.Valid;
import ma.ensa.academic.dto.*;
import ma.ensa.academic.entity.*;
import ma.ensa.academic.service.AcademicService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/academic")
public class AcademicController {
 private final AcademicService service;
 @Value("${academic.simulation.delay-ms:0}")
 private long delayMs;
 public AcademicController(AcademicService s)
        {service=s;}

 @PostMapping("/students") @ResponseStatus(HttpStatus.CREATED)
 public Student createStudent(@Valid @RequestBody StudentRequest r)
 {
  return service.createStudent(r);
 }

 @GetMapping("/students") public List<Student> students(){
  return service.students();
 }

 @GetMapping("/students/{id}")
 public Student student(@PathVariable Long id)
 {return service.student(id);}

 @PostMapping("/courses")
 @ResponseStatus(HttpStatus.CREATED)
 public Course createCourse(@Valid @RequestBody CourseRequest r)
 {return service.createCourse(r);
 }

 @GetMapping("/courses")
 public List<Course> courses(){
  return service.courses();}

 @GetMapping("/courses/{id}")
 public Course course(@PathVariable Long id)
 {return service.course(id);
 }

 @PostMapping("/courses/{id}/prerequisites/{prerequisiteId}")
 @ResponseStatus(HttpStatus.CREATED)
 public CoursePrerequisite prerequisite(@PathVariable Long id,
                                        @PathVariable Long prerequisiteId)
 {return service.addPrerequisite(id,prerequisiteId);
 }

 @PostMapping("/students/{id}/grades")
 @ResponseStatus(HttpStatus.CREATED)
 public Grade grade(@PathVariable Long id,@Valid @RequestBody GradeRequest r)
 {return service.addGrade(id,r);}

 @GetMapping("/students/{id}/eligibility/{courseId}")
 public EligibilityResponse eligibility(
         @PathVariable Long id,
         @PathVariable Long courseId) {

  if (delayMs > 0) {
   try {
    Thread.sleep(delayMs);
   } catch (InterruptedException e) {
    Thread.currentThread().interrupt();

    throw new ResponseStatusException(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Academic verification interrupted"
    );
   }
  }

  return service.eligibility(id, courseId);
 }
}
