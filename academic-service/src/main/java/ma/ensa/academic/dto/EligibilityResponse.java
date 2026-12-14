package ma.ensa.academic.dto;
import java.util.List;
public record EligibilityResponse(
        Long studentId,Long courseId,boolean eligible,List<String> details) {}
