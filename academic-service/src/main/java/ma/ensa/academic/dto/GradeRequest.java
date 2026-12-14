package ma.ensa.academic.dto;
import jakarta.validation.constraints.*;
public record GradeRequest(
        @NotNull Long courseId,
        @NotNull @DecimalMin("0.0") @DecimalMax("20.0") Double value)
                          {}
