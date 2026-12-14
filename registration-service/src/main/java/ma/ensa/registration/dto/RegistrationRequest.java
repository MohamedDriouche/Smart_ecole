package ma.ensa.registration.dto;
import jakarta.validation.constraints.NotNull;
public record RegistrationRequest(@NotNull Long studentId,@NotNull Long courseId) {}
