package eu.isygoit.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

/**
 * Categories used to group school subjects.
 */
public interface IEnumSubjectCategory {

    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {
        FUNDAMENTALS("Fondamentaux"),
        HUMANITIES("Humanités"),
        SCIENTIFIC("Scientifique"),
        LITERARY("Littéraire"),
        SPORT("Sport"),
        TECHNOLOGICAL("Technologique"),
        ARTISTIC("Artistique"),
        LANGUAGES("Langues");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        /**
         * Accepts enum names and the former free-text values stored in the database and API.
         */
        @JsonCreator
        public static Types fromValue(String value) {
            if (value == null || value.isBlank()) {
                return null;
            }
            String normalized = value.trim();
            return Arrays.stream(values())
                    .filter(category -> category.name().equalsIgnoreCase(normalized)
                            || category.meaning().equalsIgnoreCase(normalized))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown subject category: " + value));
        }

        @Override
        public String meaning() {
            return meaning;
        }
    }
}
