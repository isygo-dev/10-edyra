package eu.isygoit.service.plan.request;

import eu.isygoit.i18n.service.LocaleService;
import eu.isygoit.model.Room;
import eu.isygoit.model.Teacher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public final class LabelCatalog {

    private final LocaleService localeService;

    public LabelCatalog(LocaleService localeService) {
        this.localeService = localeService;
    }

    public String label(String name, String code) {
        if (!StringUtils.hasText(name)) {
            return Objects.toString(code, "—");
        }
        return StringUtils.hasText(code) && !name.trim().equalsIgnoreCase(code.trim())
                ? name.trim() + " (" + code.trim() + ")" : name.trim();
    }

    public String teacherLabel(Teacher teacher) {
        String name = teacher.getStaffRef() == null ? "" : (Objects.toString(teacher.getStaffRef().getFirstName(), "")
                + " " + Objects.toString(teacher.getStaffRef().getLastName(), "")).trim();
        return label(name, teacher.getCode());
    }

    public String teacherStep(List<Teacher> teachers) {
        return step(teachers.stream().map(this::teacherLabel).toList());
    }

    public String roomStep(List<Room> rooms) {
        return step(rooms.stream().map(room -> label(room.getName(), room.getCode())).toList());
    }

    public String step(List<String> labels) {
        return labels.isEmpty() ? "0" : labels.size() + " — " + labels.stream()
                .sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.joining(", "));
    }

    public String duration(long totalMinutes) {
        String hour = message("timetable.plan.duration.hour");
        String minute = message("timetable.plan.duration.minute");
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        if (hours == 0) {
            return minutes + " " + minute;
        }
        return hours + " " + hour + (minutes > 0 ? " " + minutes + " " + minute : "");
    }

    public String localeTag() {
        String languageTag = LocaleContextHolder.getLocale().toLanguageTag();
        return StringUtils.hasText(languageTag) && !"und".equalsIgnoreCase(languageTag) ? languageTag : "en";
    }

    private String message(String key) {
        Locale locale = LocaleContextHolder.getLocale();
        String value = localeService.getMessage(key, locale);
        if (!StringUtils.hasText(value) || key.equals(value)) {
            value = localeService.getMessage(key, Locale.ENGLISH);
        }
        if (!StringUtils.hasText(value) || key.equals(value)) {
            throw new IllegalStateException("Missing translation for " + key);
        }
        return value;
    }
}
