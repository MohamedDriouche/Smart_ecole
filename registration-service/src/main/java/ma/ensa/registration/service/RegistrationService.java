package ma.ensa.registration.service;

import ma.ensa.registration.client.AcademicClient;
import ma.ensa.registration.dto.*;
import ma.ensa.registration.entity.Registration;
import ma.ensa.registration.repository.RegistrationRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RegistrationService {

 private static final Logger log =
         LoggerFactory.getLogger(RegistrationService.class);

 private final RegistrationRepository repo;
 private final AcademicClient academic;

 public RegistrationService(
         RegistrationRepository repo,
         AcademicClient academic) {

  this.repo = repo;
  this.academic = academic;
 }

 public Registration register(RegistrationRequest r) {

  AcademicStudent student = getStudent(r.studentId());
  AcademicCourse course = getCourse(r.courseId());

  if (repo.existsByStudentIdAndCourseId(
          r.studentId(), r.courseId())) {

   throw new ResponseStatusException(
           HttpStatus.CONFLICT,
           "ALREADY_REGISTERED"
   );
  }

  EligibilityResponse e;

  try {
   e = academic.getEligibility(
           r.studentId(), r.courseId()
   );
  } catch (RestClientException | CallNotPermittedException ex) {
   throw unavailable(ex);
  }

  if (e == null) {
   throw unavailable(
           new IllegalStateException("Empty eligibility response")
   );
  }

  if (!e.eligible()) {
   throw new ResponseStatusException(
           HttpStatus.CONFLICT,
           "PREREQUISITE_NOT_MET: "
                   + String.join("; ", e.details())
   );
  }

  if (repo.countByCourseIdAndStatus(
          course.id(), "CONFIRMED") >= course.capacity()) {

   throw new ResponseStatusException(
           HttpStatus.CONFLICT,
           "COURSE_FULL"
   );
  }

  return repo.save(
          new Registration(student.id(), course.id())
  );
 }

 private AcademicStudent getStudent(Long id) {

  try {
   AcademicStudent student = academic.getStudent(id);

   if (student == null) {
    throw unavailable(
            new IllegalStateException("Empty student response")
    );
   }

   return student;

  } catch (HttpClientErrorException.NotFound ex) {

   throw new ResponseStatusException(
           HttpStatus.NOT_FOUND,
           "STUDENT_NOT_FOUND"
   );

  } catch (RestClientException | CallNotPermittedException ex) {
   throw unavailable(ex);
  }
 }

 private AcademicCourse getCourse(Long id) {

  try {
   AcademicCourse course = academic.getCourse(id);

   if (course == null) {
    throw unavailable(
            new IllegalStateException("Empty course response")
    );
   }

   return course;

  } catch (HttpClientErrorException.NotFound ex) {

   throw new ResponseStatusException(
           HttpStatus.NOT_FOUND,
           "COURSE_NOT_FOUND"
   );

  } catch (RestClientException | CallNotPermittedException ex) {
   throw unavailable(ex);
  }
 }

 private ResponseStatusException unavailable(Exception ex) {

  log.warn(
          "Academic Service indisponible : {}",
          ex.getClass().getSimpleName()
  );

  return new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE,
          "ACADEMIC_SERVICE_UNAVAILABLE: "
                  + "La verification des informations academiques "
                  + "est temporairement indisponible. "
                  + "Veuillez reessayer plus tard."
  );
 }

 public List<Registration> all() {
  return repo.findAll();
 }

 public Registration one(Long id) {

  return repo.findById(id).orElseThrow(() ->
          new ResponseStatusException(
                  HttpStatus.NOT_FOUND,
                  "REGISTRATION_NOT_FOUND"
          )
  );
 }

 public void cancel(Long id) {
  repo.delete(one(id));
 }
}