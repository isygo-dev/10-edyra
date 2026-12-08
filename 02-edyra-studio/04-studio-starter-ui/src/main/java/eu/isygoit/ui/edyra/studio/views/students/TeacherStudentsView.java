package eu.isygoit.ui.edyra.studio.views.students;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.shared.communication.PushMode;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentLookupDto;
import eu.isygoit.dto.data.TeacherClassDetailsDto;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.dto.data.TeacherClassPageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.context.TeacherContextResult;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordCard;
import eu.isygoit.ui.edyra.studio.views.students.dialog.TeacherStudentFileDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The students of the teacher's classes: pick one class or all of them, search by name or code, open the
 * teacher-scoped student file. Students and classes belong to PILOT; nothing is copied here. A class that cannot be
 * loaded makes the whole list an error (never a silently shorter list). The list is an {@link AbstractPaginatedView}
 * (cards or table, pagination) over the students gathered from the selected classes.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/students", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherStudentsView extends AbstractPaginatedView<TeacherStudentsView.StudentRow>
        implements HasDynamicTitle {

    /**
     * One entry of the class picker; {@code code == null} means every class of the teacher.
     */
    private record ClassOption(String code, String name) {
    }

    /**
     * One student of one class.
     */
    record StudentRow(String classCode, String className, StudentLookupDto student) {
    }

    private final TeacherContextHolder contextHolder;
    private final TeacherScheduleServiceApi scheduleService;
    private final TeacherAttendanceServiceApi attendanceService;
    private final ComboBox<ClassOption> classPicker = new ComboBox<>();
    /** The students of the selected classes, kept while the user pages and searches; null = to load. */
    private List<StudentRow> loadedRows;
    private Registration contextRegistration;
    private boolean fetchedOnce;

    public TeacherStudentsView(TeacherContextHolder contextHolder,
                               TeacherScheduleServiceApi scheduleService,
                               TeacherAttendanceServiceApi attendanceService) {
        this.contextHolder = contextHolder;
        this.scheduleService = scheduleService;
        this.attendanceService = attendanceService;

        classPicker.setLabel(I18n.t("edyra.studio.students.class"));
        classPicker.setItemLabelGenerator(ClassOption::name);
        classPicker.setAllowCustomValue(false);
        classPicker.setClearButtonVisible(false);
        classPicker.addValueChangeListener(event -> {
            if (event.isFromClient()) {
                loadedRows = null;
                loadPage(0);
            }
        });
        initPaginatedView();
        createButton.setVisible(false); // students belong to PILOT: nothing to create here
    }

    // ── data ──────────────────────────────────────────────────────────────────

    @Override
    protected PaginatedResponseDto<StudentRow> fetchPage(int page, int size) {
        TeacherContextResult context = contextHolder.current();
        if (context == null) {
            contextHolder.load();
            return null;
        }
        if (!context.isLinked()) {
            return null;
        }
        fetchedOnce = true;
        ensureClasses();
        if (classPicker.getValue() == null) {
            return null; // the teacher has no class
        }
        if (loadedRows == null) {
            loadedRows = loadRows(classPicker.getValue());
        }
        String needle = normalize(searchField.getValue());
        List<StudentRow> matching = needle.isEmpty() ? loadedRows : loadedRows.stream()
                .filter(row -> normalize(fullName(row.student()) + " " + row.student().getCode()).contains(needle))
                .toList();
        int from = Math.min(matching.size(), page * size);
        int to = Math.min(matching.size(), from + size);
        return PaginatedResponseDto.<StudentRow>builder()
                .content(matching.subList(from, to))
                .totalElements(matching.size())
                .totalPages((matching.size() + size - 1) / size)
                .pageNumber(page)
                .pageSize(size)
                .build();
    }

    private void ensureClasses() {
        if (classPicker.getListDataView().getItemCount() > 0) {
            return;
        }
        TeacherClassPageDto classes = StudioCalls.body(scheduleService.getMyClasses(null, null, null, 0, 100));
        List<TeacherClassDto> list = classes.getClasses() == null ? List.of() : classes.getClasses();
        if (list.isEmpty()) {
            return;
        }
        List<ClassOption> options = new ArrayList<>();
        options.add(new ClassOption(null, I18n.t("edyra.studio.students.all-classes")));
        list.forEach(c -> options.add(new ClassOption(c.getCode(),
                StringUtils.hasText(c.getName()) ? c.getName() : c.getCode())));
        classPicker.setItems(options);
        classPicker.setValue(options.get(0));
    }

    private List<StudentRow> loadRows(ClassOption selected) {
        List<ClassOption> targets = selected.code() == null
                ? classPicker.getListDataView().getItems().filter(o -> o.code() != null).toList()
                : List.of(selected);
        List<StudentRow> loaded = new ArrayList<>();
        for (ClassOption target : targets) {
            ResponseEntity<TeacherClassDetailsDto> response = scheduleService.getMyClass(target.code());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Class " + target.code() + " could not be loaded");
            }
            if (response.getBody().getStudents() != null) {
                response.getBody().getStudents().stream().filter(Objects::nonNull)
                        .forEach(s -> loaded.add(new StudentRow(target.code(), target.name(), s)));
            }
        }
        loaded.sort(Comparator.comparing((StudentRow r) -> Objects.toString(r.student().getLastName(), ""),
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(r -> Objects.toString(r.student().getFirstName(), ""),
                        String.CASE_INSENSITIVE_ORDER));
        return loaded;
    }

    // ── rendering ─────────────────────────────────────────────────────────────

    @Override
    protected Component renderItem(StudentRow row) {
        return card(row);
    }

    private StudioRecordCard card(StudentRow row) {
        StudentLookupDto student = row.student();
        Runnable open = () -> open(row);
        return StudioRecordCard.of(VaadinIcon.USER, fullName(student))
                .subtitle(student.getCode())
                .row(VaadinIcon.USERS, I18n.t("edyra.studio.students.class"), row.className())
                .action(VaadinIcon.USER_CARD, I18n.t("edyra.studio.student-file.open"), open)
                .onClick(open)
                .build();
    }

    private void open(StudentRow row) {
        new TeacherStudentFileDialog(scheduleService, attendanceService, row.classCode(),
                row.student().getCode()).open();
    }

    /**
     * Table mode: the same page as the cards, with the card actions in the last column.
     */
    @Override
    protected boolean configureGrid(Grid<StudentRow> grid) {
        grid.addColumn(row -> row.student().getCode()).setHeader(I18n.t("edyra.studio.students.column.code"))
                .setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(row -> fullName(row.student())).setHeader(I18n.t("edyra.studio.students.column.name"))
                .setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(StudentRow::className).setHeader(I18n.t("edyra.studio.students.class"))
                .setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(StudentRow item, String search) {
        return true; // applied before pagination, in fetchPage
    }

    @Override
    protected void onSearchChanged() {
        loadPage(0);
    }

    @Override
    protected void onRefreshRequested() {
        loadedRows = null;
        refresh();
    }

    @Override
    protected void openCreateDialog() {
        throw new UnsupportedOperationException("Students are managed by EDYRA Pilot");
    }

    @Override
    protected Component buildPreToolbarContent() {
        return new TeacherContextPanel(contextHolder);
    }

    @Override
    protected List<Component> buildToolbarFilters() {
        return List.of(classPicker);
    }

    @Override
    protected String extractErrorMessage(Exception e) {
        return StudioCalls.userMessage(e);
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"studio-students-page"};
    }

    @Override
    protected String getTitleKey() {
        return "edyra.studio.nav.students";
    }

    @Override
    protected String getSubtitleKey() {
        return "edyra.studio.students.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "edyra.studio.student-file.open";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "edyra.studio.students.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "edyra.studio.students.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "edyra.studio.students.empty.message";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USERS;
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav.students");
    }

    // ── teacher context ───────────────────────────────────────────────────────

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI ui = event.getUI();
        ui.getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        contextRegistration = contextHolder.addResultListener(result -> ui.access(() -> {
            if (isAttached() && result.isLinked()) {
                loadedRows = null;
                loadPage(0);
            }
        }));
        TeacherContextResult current = contextHolder.current();
        if (current == null) {
            contextHolder.load();
        } else if (current.isLinked() && !fetchedOnce) {
            loadPage(0);
        }
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (contextRegistration != null) {
            contextRegistration.remove();
            contextRegistration = null;
        }
        super.onDetach(event);
    }

    private static String fullName(StudentLookupDto student) {
        return Stream.of(student.getFirstName(), student.getLastName())
                .filter(StringUtils::hasText).collect(Collectors.joining(" "));
    }

    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
