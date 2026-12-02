package esprit.canditature.dto;

import java.time.LocalDate;

/** Candidature enriched with its candidate and job. */
public record CandidatureResponse(
        Long id,
        String motivation,
        LocalDate applicationDate,
        Candidate candidate,
        JobResponse job
) {
}
