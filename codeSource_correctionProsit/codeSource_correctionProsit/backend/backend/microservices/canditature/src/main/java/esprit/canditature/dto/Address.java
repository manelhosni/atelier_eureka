package esprit.canditature.dto;

/** JSON address received from CANDIDAT. */
public record Address(Long id, String street, String houseNumber, String zipCode, Long candidateId) {
}
