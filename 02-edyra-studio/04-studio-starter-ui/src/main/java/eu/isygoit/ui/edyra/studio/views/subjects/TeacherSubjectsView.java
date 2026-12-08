package eu.isygoit.ui.edyra.studio.views.subjects;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordListView;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog.SubjectRef;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * The subjects the teacher teaches and the classes they teach them to, read from the published timetable. Subjects
 * belong to PILOT; this page only shows them and leads to the teacher's own material for each (lesson plans,
 * homework).
 */
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/subjects", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherSubjectsView extends StudioRecordListView<SubjectRef> implements HasDynamicTitle {

    private final TeacherTeachingCatalog catalog;

    public TeacherSubjectsView(TeacherContextHolder contextHolder, TeacherTeachingCatalog catalog) {
        super(contextHolder, "edyra.studio.nav.subjects", "edyra.studio.subjects.subtitle",
                "edyra.studio.nav.subjects", "edyra.studio.subjects.search", VaadinIcon.ABACUS,
                "edyra.studio.subjects.empty.title", "edyra.studio.subjects.empty.message", List.of(), "");
        this.catalog = catalog;
        initPaginatedView();
        hideCreateButton(); // the subjects come from PILOT: nothing to create here
    }

    @Override
    protected StudioPageDto<SubjectRef> fetch(String search, String status, int page, int size) {
        String needle = search == null ? null : search.toLowerCase(Locale.ROOT);
        List<SubjectRef> matching = catalog.subjects().stream()
                .filter(subject -> needle == null
                        || subject.toString().toLowerCase(Locale.ROOT).contains(needle)
                        || String.valueOf(subject.code()).toLowerCase(Locale.ROOT).contains(needle))
                .toList();
        int from = Math.min(matching.size(), page * size);
        int to = Math.min(matching.size(), from + size);
        return StudioPageDto.<SubjectRef>builder()
                .content(matching.subList(from, to))
                .totalElements(matching.size())
                .totalPages((matching.size() + size - 1) / size)
                .page(page)
                .size(size)
                .build();
    }

    @Override
    protected StudioRecordCard card(SubjectRef subject) {
        return StudioRecordCard.of(VaadinIcon.ABACUS, subject.toString())
                .subtitle(subject.code())
                .row(VaadinIcon.USERS, I18n.t("edyra.studio.subjects.classes"), classes(subject))
                .action(VaadinIcon.EDIT, I18n.t("edyra.studio.nav.lesson-plans"),
                        () -> UI.getCurrent().navigate("edyra-studio/lesson-plans"))
                .action(VaadinIcon.TASKS, I18n.t("edyra.studio.nav.assignments"),
                        () -> UI.getCurrent().navigate("edyra-studio/assignments"))
                .build();
    }

    /**
     * Table mode: the same page as the cards, with the card actions in the last column.
     */
    @Override
    protected boolean configureGrid(Grid<SubjectRef> grid) {
        grid.addColumn(SubjectRef::toString).setHeader(I18n.t("edyra.studio.subjects.column.name"))
                .setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(SubjectRef::code).setHeader(I18n.t("edyra.studio.subjects.column.code"))
                .setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(TeacherSubjectsView::classes).setHeader(I18n.t("edyra.studio.subjects.classes"))
                .setAutoWidth(true).setFlexGrow(1);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected void create() {
        // no creation: the subjects come from PILOT
    }

    private static String classes(SubjectRef subject) {
        return subject.classes().stream().map(Object::toString).collect(Collectors.joining(", "));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav.subjects");
    }
}
