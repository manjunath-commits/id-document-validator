package mrz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Usage: java -cp out mrz.Main samples/passport.txt [more files] */
public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java -cp out mrz.Main <file> [more files]");
            return;
        }
        DocumentValidator validator = new DocumentValidator();
        for (String file : args) {
            System.out.println("== " + file);
            try {
                List<String> lines = Files.readAllLines(Path.of(file)).stream()
                        .map(String::trim)
                        .filter(line -> !line.isEmpty())
                        .toList();
                print(validator.validate(lines, LocalDate.now()));
            } catch (IOException e) {
                System.out.println("Could not read the file");
            } catch (MrzException e) {
                System.out.println("UNREADABLE: " + e.getMessage());
            }
        }
    }

    private static void print(Result result) {
        Document d = result.document();
        System.out.println("Name:        " + d.givenNames() + " " + d.surname());
        System.out.println("Document:    " + d.type() + " " + d.number() + " (" + d.issuingCountry() + ")");
        System.out.println("Nationality: " + d.nationality());
        System.out.println("Born:        " + d.birthDate());
        System.out.println("Expires:     " + d.expiryDate());
        System.out.println(result.isValid() ? "Result:      VALID" : "Result:      INVALID");
        result.problems().forEach(problem -> System.out.println("  - " + problem));
    }
}
