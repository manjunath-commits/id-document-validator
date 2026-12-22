package mrz;

import java.time.LocalDate;
import java.util.List;

/** Picks the parser that fits the text and runs it. */
public class DocumentValidator {

    private final List<MrzParser> parsers = List.of(new PassportParser(), new IdCardParser());

    public Result validate(List<String> lines, LocalDate today) {
        for (MrzParser parser : parsers) {
            if (parser.supports(lines)) {
                return parser.parse(lines, today);
            }
        }
        throw new MrzException("Expected 2 lines of 44 characters or 3 lines of 30");
    }
}
