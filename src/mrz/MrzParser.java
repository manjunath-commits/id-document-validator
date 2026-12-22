package mrz;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Shared steps for every document format. Each subclass knows where its own fields are. */
public abstract class MrzParser {

    private final int lineCount;
    private final int lineLength;

    protected MrzParser(int lineCount, int lineLength) {
        this.lineCount = lineCount;
        this.lineLength = lineLength;
    }

    public boolean supports(List<String> lines) {
        return lines.size() == lineCount
                && lines.stream().allMatch(line -> line.length() == lineLength);
    }

    public Result parse(List<String> lines, LocalDate today) {
        for (String line : lines) {
            if (!line.matches("[A-Z0-9<]+")) {
                throw new MrzException("Only A-Z, 0-9 and < are allowed: " + line);
            }
        }
        List<String> problems = new ArrayList<>();
        Document document = read(lines, today, problems);
        if (document.expiryDate().isBefore(today)) {
            problems.add("Document expired on " + document.expiryDate());
        }
        return new Result(document, problems);
    }

    protected abstract Document read(List<String> lines, LocalDate today, List<String> problems);

    protected static void check(String field, String text, char digit, List<String> problems) {
        if (!CheckDigit.matches(text, digit)) {
            problems.add(field + " check digit is wrong");
        }
    }

    protected static String clean(String text) {
        return text.replace('<', ' ').trim();
    }

    /** Names look like SURNAME<<GIVEN<NAMES. */
    protected static String[] names(String text) {
        String[] parts = text.split("<<", 2);
        return new String[] {clean(parts[0]), parts.length > 1 ? clean(parts[1]) : ""};
    }

    /** Only two year digits are stored, so a birth date in the future must belong to the 1900s. */
    protected static LocalDate birthDate(String text, LocalDate today) {
        LocalDate date = date(text);
        return date.isAfter(today) ? date(text, 1900) : date;
    }

    protected static LocalDate date(String text) {
        return date(text, 2000);
    }

    private static LocalDate date(String text, int century) {
        try {
            return LocalDate.of(
                    century + Integer.parseInt(text.substring(0, 2)),
                    Integer.parseInt(text.substring(2, 4)),
                    Integer.parseInt(text.substring(4, 6)));
        } catch (DateTimeException | NumberFormatException e) {
            throw new MrzException("Invalid date: " + text);
        }
    }
}
