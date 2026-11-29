package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.data.provider.DataProvider;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Server-side student picker shared by Studio forms.
 */
@Slf4j
public final class StudentPicker {

    private static final int MIN_FILTER_LENGTH = 3;
    private static final int PAGE_SIZE = 20;

    private StudentPicker() {
    }

    public static ComboBox<StudentMinDto> create(StudentServiceApi service, String labelKey) {
        ComboBox<StudentMinDto> picker = new ComboBox<>(I18n.t(labelKey));
        picker.setWidthFull();
        picker.setPageSize(PAGE_SIZE);
        picker.setClearButtonVisible(true);
        picker.setAllowCustomValue(false);
        picker.setPlaceholder(I18n.t("student.lookup.placeholder"));
        picker.setHelperText(I18n.t("student.lookup.helper"));
        picker.setItemLabelGenerator(StudentPicker::label);
        picker.setItems(DataProvider.fromFilteringCallbacks(
                query -> fetch(service, query.getFilter().orElse(""), query.getOffset(), query.getLimit()),
                query -> count(service, query.getFilter().orElse(""))
        ));
        return picker;
    }

    public static Optional<StudentMinDto> findByCode(StudentServiceApi service, String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        String normalized = code.trim();
        if (!normalized.matches("[\\p{L}\\p{N}_.-]+")) {
            throw new IllegalArgumentException("Student code contains unsupported criteria characters");
        }
        PaginatedResponseDto<StudentDto> page = filteredPage(service, "code = \"" + normalized + "\"", 0, 1);
        return page.getContent().stream()
                .filter(student -> normalized.equals(student.getCode()))
                .map(student -> (StudentMinDto) student)
                .findFirst();
    }

    public static void selectByCode(ComboBox<StudentMinDto> picker, StudentServiceApi service, String code) {
        findByCode(service, code).ifPresent(picker::setValue);
    }

    private static Stream<StudentMinDto> fetch(StudentServiceApi service, String filter, int offset, int limit) {
        String criteria = criteria(filter);
        if (criteria == null || limit <= 0) {
            return Stream.empty();
        }
        int pageNumber = offset / limit;
        int pageOffset = offset % limit;
        PaginatedResponseDto<StudentDto> page = filteredPage(service, criteria, pageNumber, limit);
        return page.getContent().stream()
                .skip(pageOffset)
                .limit(limit)
                .map(student -> (StudentMinDto) student);
    }

    private static int count(StudentServiceApi service, String filter) {
        String criteria = criteria(filter);
        if (criteria == null) {
            return 0;
        }
        return Math.toIntExact(filteredPage(service, criteria, 0, 1).getTotalElements());
    }

    private static PaginatedResponseDto<StudentDto> filteredPage(
            StudentServiceApi service, String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null || response.getBody().getContent() == null) {
            log.error("Student lookup returned an invalid response");
            throw new IllegalStateException("Student lookup failed");
        }
        return response.getBody();
    }

    private static String criteria(String filter) {
        if (filter == null || filter.trim().length() < MIN_FILTER_LENGTH) {
            return null;
        }
        List<String> terms = Arrays.stream(filter.trim().toLowerCase(Locale.ROOT)
                        .split("[^\\p{L}\\p{N}'._-]+"))
                .filter(term -> !term.isBlank())
                .toList();
        if (terms.isEmpty()) {
            return null;
        }
        if (terms.size() == 1) {
            String value = "\"" + terms.get(0) + "\"";
            return "(code ~ " + value + " | firstName ~ " + value + " | lastName ~ " + value + ")";
        }
        String firstName = String.join(" ", terms.subList(0, terms.size() - 1));
        String lastName = terms.get(terms.size() - 1);
        String fullQuery = String.join(" ", terms);
        return "(firstName ~ \"" + firstName + "\" & lastName ~ \"" + lastName + "\")"
                + " | code ~ \"" + fullQuery + "\"";
    }

    private static String label(StudentMinDto student) {
        String firstName = student.getFirstName() == null ? "" : student.getFirstName().trim();
        String lastName = student.getLastName() == null ? "" : student.getLastName().trim();
        String fullName = (firstName + " " + lastName).trim();
        if (fullName.isBlank()) {
            fullName = student.getCode() == null ? "" : student.getCode();
        }
        return student.getCode() == null || student.getCode().isBlank()
                ? fullName : fullName + " (" + student.getCode() + ")";
    }
}
