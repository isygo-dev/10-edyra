package eu.isygoit.dto.data;

/**
 * One line of the pre-check result table.
 *
 * @param requiredMinutes  demand; minutes when {@code unit} is MINUTES, a plain count when COUNT
 * @param availableMinutes capacity or limit, same unit as {@code requiredMinutes}
 * @param unit             {@code MINUTES} (default) or {@code COUNT}
 */
public record TimetablePlanPrecheckCheckDto(
        String code,
        String severity,
        String labelKey,
        String scope,
        Long requiredMinutes,
        Long availableMinutes,
        String detailKey,
        String fixHint,
        String unit) {

    public static final String UNIT_MINUTES = "MINUTES";
    public static final String UNIT_COUNT = "COUNT";

    public TimetablePlanPrecheckCheckDto {
        unit = unit == null || unit.isBlank() ? UNIT_MINUTES : unit;
    }

    public TimetablePlanPrecheckCheckDto(String code, String severity, String labelKey, String scope,
                                         Long requiredMinutes, Long availableMinutes, String detailKey,
                                         String fixHint) {
        this(code, severity, labelKey, scope, requiredMinutes, availableMinutes, detailKey, fixHint,
                UNIT_MINUTES);
    }
}
