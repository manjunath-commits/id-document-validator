package mrz;

import java.time.LocalDate;
import java.util.List;

/** ID cards (format TD1): three lines of 30 characters. */
public class IdCardParser extends MrzParser {

    public IdCardParser() {
        super(3, 30);
    }

    @Override
    protected Document read(List<String> lines, LocalDate today, List<String> problems) {
        String first = lines.get(0);
        String second = lines.get(1);

        check("Document number", first.substring(5, 14), first.charAt(14), problems);
        check("Birth date", second.substring(0, 6), second.charAt(6), problems);
        check("Expiry date", second.substring(8, 14), second.charAt(14), problems);
        check("Overall",
                first.substring(5) + second.substring(0, 7)
                        + second.substring(8, 15) + second.substring(18, 29),
                second.charAt(29), problems);

        String[] names = names(lines.get(2));
        return new Document(
                clean(first.substring(0, 2)),
                clean(first.substring(2, 5)),
                names[0],
                names[1],
                clean(first.substring(5, 14)),
                clean(second.substring(15, 18)),
                birthDate(second.substring(0, 6), today),
                clean(second.substring(7, 8)),
                date(second.substring(8, 14)));
    }
}
