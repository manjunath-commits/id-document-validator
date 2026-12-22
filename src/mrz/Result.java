package mrz;

import java.util.List;

/** A parsed document and any problems found in it. */
public record Result(Document document, List<String> problems) {

    public boolean isValid() {
        return problems.isEmpty();
    }
}
