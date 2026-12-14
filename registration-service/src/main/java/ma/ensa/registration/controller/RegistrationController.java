package ma.ensa.registration.controller;
import jakarta.validation.Valid;
import ma.ensa.registration.dto.RegistrationRequest;
import ma.ensa.registration.entity.Registration;
import ma.ensa.registration.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/registrations")
public class RegistrationController
{
 private final RegistrationService service;
 public RegistrationController(RegistrationService s)
 {service=s;}

 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public Registration register(@Valid @RequestBody RegistrationRequest r)
 {return service.register(r);}

 @GetMapping
 public List<Registration> all(){
  return service.all();}

 @GetMapping("/{id}")
 public Registration one(@PathVariable Long id)
 {return service.one(id);}

 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void cancel(@PathVariable Long id){service.cancel(id);}
}
