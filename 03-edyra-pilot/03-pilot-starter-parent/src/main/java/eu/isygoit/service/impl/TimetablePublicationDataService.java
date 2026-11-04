package eu.isygoit.service.impl;

import com.itextpdf.text.DocumentException;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.RecipientEmailProjection;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TeacherRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.service.TimetablePdfGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TimetablePublicationDataService {

    private final TimeTableRepository timetableRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final TimetablePdfGenerator pdfGenerator;

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public Optional<TimetablePublicationData> prepare(String tenant, String timetableCode)
            throws DocumentException, IOException {
        TimeTable timetable = timetableRepository.findByTenantAndCodeForPublication(tenant, timetableCode)
                .orElse(null);
        if (timetable == null || !StringUtils.hasText(timetable.getSchoolClass())) {
            return Optional.empty();
        }

        String className = schoolClassRepository.findByTenantAndCode(tenant, timetable.getSchoolClass())
                .map(schoolClass -> schoolClass.getName())
                .orElse(timetable.getSchoolClass());
        Map<String, TimetablePublicationData.Recipient> recipients = new LinkedHashMap<>();

        addRecipients(recipients,
                studentRepository.findActiveStudentRecipientsInClass(tenant, timetable.getSchoolClass()),
                "student");
        addRecipients(recipients,
                studentRepository.findActiveParentRecipientsInClass(tenant, timetable.getSchoolClass()),
                "parent");

        List<String> teacherCodes = timetable.getSlots() == null ? List.of() : timetable.getSlots().stream()
                .filter(Objects::nonNull)
                .map(TimeTableSlot::getTeacher)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        if (!teacherCodes.isEmpty()) {
            addRecipients(recipients, teacherRepository.findRecipientsByTenantAndCodes(tenant, teacherCodes),
                    "teacher");
        }

        return Optional.of(new TimetablePublicationData(
                timetable.getCode(),
                value(timetable.getName()),
                className,
                value(timetable.getStartDate() == null ? null : timetable.getStartDate().toString()),
                value(timetable.getEndDate() == null ? null : timetable.getEndDate().toString()),
                pdfGenerator.generate(timetable, className),
                List.copyOf(recipients.values())
        ));
    }

    private void addRecipients(Map<String, TimetablePublicationData.Recipient> recipients,
                               List<RecipientEmailProjection> projections,
                               String type) {
        for (RecipientEmailProjection projection : projections) {
            String email = projection.getEmail();
            if (!StringUtils.hasText(email)) {
                continue;
            }
            String normalizedEmail = email.trim();
            recipients.putIfAbsent(normalizedEmail.toLowerCase(Locale.ROOT),
                    new TimetablePublicationData.Recipient(
                            normalizedEmail,
                            fullName(projection.getFirstName(), projection.getLastName()),
                            type));
        }
    }

    private String fullName(String firstName, String lastName) {
        return (value(firstName) + " " + value(lastName)).trim();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }
}
