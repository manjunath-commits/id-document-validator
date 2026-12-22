package mrz;

import java.time.LocalDate;
import java.util.List;

/** Small test runner that needs no libraries. Uses the made-up "Utopia" specimens from ICAO Doc 9303. */
public class ValidatorTest {

    private static final LocalDate BEFORE_EXPIRY = LocalDate.of(2011, 1, 1);
    private static final List<String> PASSPORT = List.of(
            "P<UTOERIKSSON<<ANNA<MARIA<<<<<<<<<<<<<<<<<<<",
            "L898902C36UTO7408122F1204159ZE184226B<<<<<10");
    private static final List<String> ID_CARD = List.of(
            "I<UTOD231458907<<<<<<<<<<<<<<<",
            "7408122F1204159UTO<<<<<<<<<<<6",
            "ERIKSSON<<ANNA<MARIA<<<<<<<<<<");

    private static final DocumentValidator VALIDATOR = new DocumentValidator();
    private static int failures;

    public static void main(String[] args) {
        expect("check digit", CheckDigit.calculate("L898902C3") == 6);

        Result passport = VALIDATOR.validate(PASSPORT, BEFORE_EXPIRY);
        expect("valid passport", passport.isValid());
        expect("surname", passport.document().surname().equals("ERIKSSON"));
        expect("given names", passport.document().givenNames().equals("ANNA MARIA"));
        expect("birth year is 1974", passport.document().birthDate().equals(LocalDate.of(1974, 8, 12)));

        Result card = VALIDATOR.validate(ID_CARD, BEFORE_EXPIRY);
        expect("valid ID card", card.isValid());
        expect("ID card number", card.document().number().equals("D23145890"));

        List<String> changed = List.of(PASSPORT.get(0), PASSPORT.get(1).replace("L898902C3", "L898902C4"));
        expect("changed number is caught", VALIDATOR.validate(changed, BEFORE_EXPIRY).problems()
                .contains("Document number check digit is wrong"));

        Result expired = VALIDATOR.validate(PASSPORT, LocalDate.of(2012, 4, 16));
        expect("expired passport", expired.problems().equals(List.of("Document expired on 2012-04-15")));
        expect("valid on its last day", VALIDATOR.validate(PASSPORT, LocalDate.of(2012, 4, 15)).isValid());

        expectUnreadable("wrong length", List.of("P<UTO"));
        expectUnreadable("lowercase letters", List.of(PASSPORT.get(0).toLowerCase(), PASSPORT.get(1)));
        expectUnreadable("impossible date", List.of(PASSPORT.get(0), PASSPORT.get(1).replace("740812", "741312")));

        System.out.println(failures == 0 ? "All tests passed" : failures + " test(s) failed");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void expect(String name, boolean passed) {
        System.out.println((passed ? "PASS  " : "FAIL  ") + name);
        if (!passed) {
            failures++;
        }
    }

    private static void expectUnreadable(String name, List<String> lines) {
        try {
            VALIDATOR.validate(lines, BEFORE_EXPIRY);
            expect(name, false);
        } catch (MrzException e) {
            expect(name, true);
        }
    }
}
