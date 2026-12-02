package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Request body for creating a candidature. */
public record CandidatureRequest(
        @NotNull Long candidateId,
        @NotNull Long jobId,
        @NotBlank String motivation,
        LocalDate applicationDate
) {
}
