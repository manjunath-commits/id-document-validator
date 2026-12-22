package mrz;

import java.time.LocalDate;
import java.util.List;

/** Passports (format TD3): two lines of 44 characters. */
public class PassportParser extends MrzParser {

    public PassportParser() {
        super(2, 44);
    }

    @Override
    protected Document read(List<String> lines, LocalDate today, List<String> problems) {
        String first = lines.get(0);
        String second = lines.get(1);

        check("Document number", second.substring(0, 9), second.charAt(9), problems);
        check("Birth date", second.substring(13, 19), second.charAt(19), problems);
        check("Expiry date", second.substring(21, 27), second.charAt(27), problems);
        check("Personal number", second.substring(28, 42), second.charAt(42), problems);
        check("Overall",
                second.substring(0, 10) + second.substring(13, 20) + second.substring(21, 43),
                second.charAt(43), problems);

        String[] names = names(first.substring(5));
        return new Document(
                clean(first.substring(0, 2)),
                clean(first.substring(2, 5)),
                names[0],
                names[1],
                clean(second.substring(0, 9)),
                clean(second.substring(10, 13)),
                birthDate(second.substring(13, 19), today),
                clean(second.substring(20, 21)),
                date(second.substring(21, 27)));
    }
}
