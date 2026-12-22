package mrz;

import java.time.LocalDate;

/** The details read from one document. A record is immutable, so they cannot change after parsing. */
public record Document(
        String type,
        String issuingCountry,
        String surname,
        String givenNames,
        String number,
        String nationality,
        LocalDate birthDate,
        String sex,
        LocalDate expiryDate) {
}
