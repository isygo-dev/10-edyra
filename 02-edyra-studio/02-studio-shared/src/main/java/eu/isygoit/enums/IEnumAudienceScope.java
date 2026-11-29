package eu.isygoit.enums;

/**
 * How broad a {@code RecipientCriterion} is.
 *
 * <ul>
 *   <li>{@link Types#ALL}   — every recipient of the given kind (no
 *       {@code scopeCode});</li>
 *   <li>{@link Types#LEVEL} — recipients attached to a school level
 *       ({@code scopeCode} = level code, e.g. {@code CP});</li>
 *   <li>{@link Types#CLASS} — recipients attached to a school class
 *       ({@code scopeCode} = class code, e.g. {@code 6A}).</li>
 * </ul>
 */
public interface IEnumAudienceScope {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        ALL("ALL"),
        LEVEL("LEVEL"),
        CLASS("CLASS");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        @Override
        public String meaning() {
            return meaning;
        }
    }
}