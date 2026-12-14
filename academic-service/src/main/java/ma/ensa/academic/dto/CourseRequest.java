package ma.ensa.academic.dto;
import jakarta.validation.constraints.*;
public record CourseRequest(
        @NotBlank String code,
        @NotBlank String title,
        @NotNull @Min(1) Integer capacity) {}
