package eu.isygoit.ui.edyra.studio.views.lessonplans;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonPlanDto;
import eu.isygoit.edyra.feign.studio.TeacherLessonPlanFeignService;
import eu.isygoit.enums.IEnumLessonPlanStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordCard;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordListView;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog;
import jakarta.annotation.security.PermitAll;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The teacher's reusable lesson plans: search, filter by status, create, edit, duplicate, archive and restore.
 * Plans are STUDIO records private to their author; subjects and classes only come from PILOT.
 */
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/lesson-plans", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherLessonPlansView extends StudioRecordListView<TeacherLessonPlanDto> implements HasDynamicTitle {

    static final String STATUS_PREFIX = "edyra.studio.plan.status";

    private final TeacherLessonPlanFeignService service;
    private final TeacherTeachingCatalog catalog;

    public TeacherLessonPlansView(TeacherContextHolder contextHolder, TeacherLessonPlanFeignService service,
                                  TeacherTeachingCatalog catalog) {
        super(contextHolder, "edyra.studio.nav.lesson-plans", "edyra.studio.plans.subtitle",
                "edyra.studio.plans.create", "edyra.studio.plans.search", VaadinIcon.EDIT,
                "edyra.studio.plans.empty.title", "edyra.studio.plans.empty.message",
                Arrays.stream(IEnumLessonPlanStatus.Types.values()).map(Enum::name).toList(), STATUS_PREFIX);
        this.service = service;
        this.catalog = catalog;
        initPaginatedView();
    }

    @Override
    protected StudioPageDto<TeacherLessonPlanDto> fetch(String search, String status, int page, int size) {
        return StudioCalls.body(service.findMyPlans(search, status, null, page, size));
    }

    /**
     * Table mode: the same page as the cards, with the card actions in the last column.
     */
    @Override
    protected boolean configureGrid(Grid<TeacherLessonPlanDto> grid) {
        grid.addColumn(TeacherLessonPlanDto::getTitle).setHeader(I18n.t("edyra.studio.plans.column.title"))
                .setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(TeacherLessonPlanDto::getSubjectName).setHeader(I18n.t("edyra.studio.plans.column.subject"))
                .setAutoWidth(true);
        grid.addColumn(plan -> plan.getDurationMinutes() == null ? ""
                        : I18n.t("edyra.studio.plans.minutes", plan.getDurationMinutes()))
                .setHeader(I18n.t("edyra.studio.plans.column.duration")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(plan -> plan.getSteps() == null ? 0 : plan.getSteps().size())
                .setHeader(I18n.t("edyra.studio.plans.steps.count")).setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(plan -> StudioEnumTag.of(plan.getStatus(), STATUS_PREFIX))
                .setHeader(I18n.t("edyra.studio.list.status")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(plan -> plan.getUpdateDate() == null ? "" : LocaleAwareDateFormat.format(plan.getUpdateDate()))
                .setHeader(I18n.t("edyra.studio.list.updated")).setAutoWidth(true).setFlexGrow(0);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected StudioRecordCard card(TeacherLessonPlanDto plan) {
        boolean archived = plan.getStatus() == IEnumLessonPlanStatus.Types.ARCHIVED;
        String subtitle = Stream.of(plan.getSubjectName(), plan.getDurationMinutes() == null ? null
                        : I18n.t("edyra.studio.plans.minutes", plan.getDurationMinutes()))
                .filter(StringUtils::hasText).collect(Collectors.joining(" · "));
        StudioRecordCard.Builder card = StudioRecordCard.of(VaadinIcon.EDIT, plan.getTitle())
                .subtitle(subtitle)
                .status(StudioEnumTag.of(plan.getStatus(), STATUS_PREFIX))
                .row(VaadinIcon.LIST_OL, I18n.t("edyra.studio.plans.steps.count"),
                        plan.getSteps() == null || plan.getSteps().isEmpty() ? null
                                : Integer.toString(plan.getSteps().size()))
                .row(VaadinIcon.CLOCK, I18n.t("edyra.studio.list.updated"),
                        plan.getUpdateDate() == null ? null : LocaleAwareDateFormat.format(plan.getUpdateDate()));
        if (!archived) {
            card.action(VaadinIcon.EDIT, I18n.t("edyra.studio.list.edit"), () -> edit(plan))
                    .action(VaadinIcon.COPY, I18n.t("edyra.studio.plans.duplicate"), () -> duplicate(plan))
                    .action(VaadinIcon.ARCHIVE, I18n.t("edyra.studio.plans.archive"), () -> archive(plan))
                    .onClick(() -> edit(plan));
        } else {
            card.action(VaadinIcon.ARROW_BACKWARD, I18n.t("edyra.studio.plans.restore"), () -> restore(plan));
        }
        return card.build();
    }

    @Override
    protected void create() {
        new LessonPlanDialog(service, catalog, null, this::reload).open();
    }

    private void edit(TeacherLessonPlanDto plan) {
        new LessonPlanDialog(service, catalog, plan, this::reload).open();
    }

    private void duplicate(TeacherLessonPlanDto plan) {
        try {
            StudioCalls.body(service.duplicateMyPlan(plan.getId()));
            notifySuccess(I18n.t("edyra.studio.plans.duplicated"));
            reload();
        } catch (RuntimeException failure) {
            notifyFailure(failure);
        }
    }

    private void archive(TeacherLessonPlanDto plan) {
        try {
            StudioCalls.body(service.archiveMyPlan(plan.getId()));
            notifySuccess(I18n.t("edyra.studio.plans.archived"));
            reload();
        } catch (RuntimeException failure) {
            notifyFailure(failure);
        }
    }

    private void restore(TeacherLessonPlanDto plan) {
        try {
            StudioCalls.body(service.restoreMyPlan(plan.getId()));
            notifySuccess(I18n.t("edyra.studio.plans.restored"));
            reload();
        } catch (RuntimeException failure) {
            notifyFailure(failure);
        }
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav.lesson-plans");
    }
}
