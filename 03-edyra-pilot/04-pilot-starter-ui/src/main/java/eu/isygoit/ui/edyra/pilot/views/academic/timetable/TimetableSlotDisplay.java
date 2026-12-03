package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.dto.data.TimetableSlotDto;

import java.util.Objects;

final class TimetableSlotDisplay {

    private TimetableSlotDisplay() {
    }

    static String subjectTitle(TimetableSlotDto slot) {
        return subjectTitle(slot.getTitle(), slot.getSubject());
    }

    static String subjectTitle(String title, String subject) {
        String display = title != null && !title.isBlank() ? title : Objects.toString(subject, "");
        int detailsSeparator = display.indexOf('—');
        return (detailsSeparator < 0 ? display : display.substring(0, detailsSeparator)).trim();
    }
}
