package ma.ensa.academic.dto;
import jakarta.validation.constraints.*;
public record StudentRequest(@NotBlank String firstName,@NotBlank String lastName,@Email @NotBlank String email) {}
