package eu.isygoit.ui.edyra.studio.views.diary;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonDeliveryDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import eu.isygoit.edyra.feign.studio.TeacherLessonDiaryFeignService;
import eu.isygoit.edyra.feign.studio.TeacherLessonPlanFeignService;
import eu.isygoit.enums.IEnumLessonDeliveryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordCard;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioReasonDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordListView;
import jakarta.annotation.security.PermitAll;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The teacher's lesson diary (cahier de texte). Above the list, the lessons of the last two weeks that still have no
 * entry; below, every entry with its status. Lessons and classes belong to PILOT's timetable; an entry only
 * references them.
 */
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/lesson-diary", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherLessonDiaryView extends StudioRecordListView<TeacherLessonDeliveryDto>
        implements HasDynamicTitle {

    static final String STATUS_PREFIX = "edyra.studio.diary.status";
    private static final int LOOKBACK_DAYS = 14;
    private static final int PENDING_SHOWN = 6;

    private final TeacherLessonDiaryFeignService service;
    private final TeacherLessonPlanFeignService planService;
    private final TeacherScheduleServiceApi scheduleService;
    private final AtomicLong pendingSequence = new AtomicLong();
    private List<PendingLesson> pending = List.of();

    private record PendingLesson(LocalDate date, TeacherLessonDto lesson) {
        LessonDiaryDialog.Target target() {
            String label = Stream.of(lesson.getSubjectName(), lesson.getClassName())
                    .filter(StringUtils::hasText).collect(Collectors.joining(" · "));
            return new LessonDiaryDialog.Target(lesson.getSlotId(), date, lesson.getSubjectCode(), label);
        }
    }

    public TeacherLessonDiaryView(TeacherContextHolder contextHolder, TeacherLessonDiaryFeignService service,
                                  TeacherLessonPlanFeignService planService,
                                  TeacherScheduleServiceApi scheduleService) {
        super(contextHolder, "edyra.studio.nav.lesson-diary", "edyra.studio.diary.subtitle",
                "edyra.studio.diary.create", "edyra.studio.diary.search", VaadinIcon.BOOK,
                "edyra.studio.diary.empty.title", "edyra.studio.diary.empty.message",
                Arrays.stream(IEnumLessonDeliveryStatus.Types.values()).map(Enum::name).toList(), STATUS_PREFIX);
        this.service = service;
        this.planService = planService;
        this.scheduleService = scheduleService;
        initPaginatedView();
    }

    @Override
    protected StudioPageDto<TeacherLessonDeliveryDto> fetch(String search, String status, int page, int size) {
        StudioPageDto<TeacherLessonDeliveryDto> result = StudioCalls.body(service.findMyEntries(
                null, null, status, null, page, size));
        if (search == null) {
            return result;
        }
        // The diary has no text search on the server: filter the fetched page by subject, class or content.
        String needle = search.toLowerCase();
        List<TeacherLessonDeliveryDto> filtered = result.getContent().stream()
                .filter(e -> Stream.of(e.getSubjectName(), e.getClassName(), e.getContentCovered())
                        .filter(Objects::nonNull).anyMatch(text -> text.toLowerCase().contains(needle)))
                .toList();
        result.setContent(filtered);
        return result;
    }

    /**
     * Table mode: the same page as the cards, with the card actions in the last column.
     */
    @Override
    protected boolean configureGrid(Grid<TeacherLessonDeliveryDto> grid) {
        grid.addColumn(entry -> LocaleAwareDateFormat.format(entry.getLessonDate()))
                .setHeader(I18n.t("edyra.studio.diary.column.date")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(TeacherLessonDeliveryDto::getSubjectName)
                .setHeader(I18n.t("edyra.studio.diary.column.subject")).setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(TeacherLessonDeliveryDto::getClassName)
                .setHeader(I18n.t("edyra.studio.diary.column.class")).setAutoWidth(true);
        grid.addColumn(TeacherLessonDeliveryDto::getPlanTitle)
                .setHeader(I18n.t("edyra.studio.diary.column.plan")).setAutoWidth(true);
        grid.addComponentColumn(entry -> StudioEnumTag.of(entry.getStatus(), STATUS_PREFIX))
                .setHeader(I18n.t("edyra.studio.list.status")).setAutoWidth(true).setFlexGrow(0);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected StudioRecordCard card(TeacherLessonDeliveryDto entry) {
        boolean withdrawn = entry.getStatus() == IEnumLessonDeliveryStatus.Types.WITHDRAWN;
        String title = Stream.of(entry.getSubjectName(), entry.getClassName())
                .filter(StringUtils::hasText).collect(Collectors.joining(" · "));
        StudioRecordCard.Builder card = StudioRecordCard.of(VaadinIcon.BOOK, title)
                .subtitle(LocaleAwareDateFormat.format(entry.getLessonDate())
                        + (StringUtils.hasText(entry.getPlanTitle()) ? " · " + entry.getPlanTitle() : ""))
                .status(StudioEnumTag.of(entry.getStatus(), STATUS_PREFIX))
                .row(VaadinIcon.EDIT, I18n.t("edyra.studio.diary.revisions"),
                        entry.getRevision() > 0 ? Integer.toString(entry.getRevision()) : null)
                .row(VaadinIcon.BAN, I18n.t("edyra.studio.diary.withdrawn-reason"),
                        withdrawn ? entry.getWithdrawalReason() : null);
        if (!withdrawn) {
            card.action(VaadinIcon.EDIT, I18n.t("edyra.studio.list.edit"), () -> edit(entry))
                    .onClick(() -> edit(entry));
        }
        if (entry.getStatus() == IEnumLessonDeliveryStatus.Types.DRAFT) {
            card.action(VaadinIcon.UPLOAD, I18n.t("edyra.studio.diary.publish"), () -> publish(entry));
        }
        if (entry.getStatus() == IEnumLessonDeliveryStatus.Types.PUBLISHED) {
            card.dangerAction(VaadinIcon.BAN, I18n.t("edyra.studio.diary.withdraw"), () -> withdraw(entry));
        }
        return card.build();
    }

    @Override
    protected void create() {
        if (pending.isEmpty()) {
            notifySuccess(I18n.t("edyra.studio.diary.nothing-to-fill"));
            return;
        }
        fill(pending.get(0));
    }

    @Override
    protected void onReload() {
        UI ui = getUI().orElse(UI.getCurrent());
        if (ui == null) {
            return;
        }
        long sequence = pendingSequence.incrementAndGet();
        ContextAwareAsync.supplyAsync(this::loadPending).whenComplete((lessons, failure) -> ui.access(() -> {
            if (!isAttached() || sequence != pendingSequence.get()) {
                return;
            }
            if (failure != null) {
                pending = List.of();
                setAboveList(null);
                return;
            }
            pending = lessons;
            setAboveList(lessons.isEmpty() ? null : pendingBlock(lessons));
        }));
    }

    /**
     * Lessons of the last two weeks that have started and have no diary entry (cover lessons included).
     */
    private List<PendingLesson> loadPending() {
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(LOOKBACK_DAYS);
        Set<String> filled = new HashSet<>();
        StudioCalls.body(service.findMyEntries(from, today, null, null, 0, FETCH_SIZE)).getContent()
                .forEach(e -> filled.add(e.getSlotId() + "@" + e.getLessonDate()));
        List<PendingLesson> result = new java.util.ArrayList<>();
        Set<LocalDate> seenWeeks = new HashSet<>();
        for (LocalDate day = today; !day.isBefore(from); day = day.minusWeeks(1)) {
            LocalDate monday = day.with(java.time.DayOfWeek.MONDAY);
            if (!seenWeeks.add(monday)) {
                continue;
            }
            TeacherWeekDto week = StudioCalls.body(scheduleService.getMyWeek(day));
            if (week.getDays() == null) {
                continue;
            }
            week.getDays().stream().filter(d -> d != null && d.getDate() != null && d.getLessons() != null)
                    .filter(d -> !d.getDate().isAfter(today) && !d.getDate().isBefore(from))
                    .forEach(d -> d.getLessons().stream()
                            .filter(lesson -> lesson.getSlotId() != null)
                            .filter(lesson -> !d.getDate().equals(today) || lesson.getStartTime() == null
                                    || !lesson.getStartTime().isAfter(LocalTime.now()))
                            .filter(lesson -> !filled.contains(lesson.getSlotId() + "@" + d.getDate()))
                            .forEach(lesson -> result.add(new PendingLesson(d.getDate(), lesson))));
        }
        result.sort(Comparator.comparing(PendingLesson::date).reversed()
                .thenComparing(p -> p.lesson().getStartTime(), Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    private Div pendingBlock(List<PendingLesson> lessons) {
        Div block = new Div();
        block.addClassName("studio-diary__pending");
        H3 title = new H3(I18n.t("edyra.studio.diary.pending.title", lessons.size()));
        title.addClassName("panel__empty__title");
        title.getStyle().set("text-align", "start");
        Div grid = new Div();
        grid.addClassName("cards-grid");
        lessons.stream().limit(PENDING_SHOWN).forEach(p -> grid.add(StudioRecordCard.of(VaadinIcon.CLOCK,
                        Stream.of(p.lesson().getSubjectName(), p.lesson().getClassName())
                                .filter(StringUtils::hasText).collect(Collectors.joining(" · ")))
                .subtitle(LocaleAwareDateFormat.format(p.date()) + " · " + p.lesson().getStartTime() + " – "
                        + p.lesson().getEndTime())
                .action(VaadinIcon.EDIT, I18n.t("edyra.studio.diary.fill"), () -> fill(p))
                .onClick(() -> fill(p))
                .build()));
        block.add(title, grid);
        return block;
    }

    private void fill(PendingLesson lesson) {
        new LessonDiaryDialog(service, planService, lesson.target(), null, this::reload).open();
    }

    private void edit(TeacherLessonDeliveryDto entry) {
        String label = Stream.of(entry.getSubjectName(), entry.getClassName())
                .filter(StringUtils::hasText).collect(Collectors.joining(" · "));
        new LessonDiaryDialog(service, planService,
                new LessonDiaryDialog.Target(entry.getSlotId(), entry.getLessonDate(), entry.getSubjectCode(), label),
                entry, this::reload).open();
    }

    private void publish(TeacherLessonDeliveryDto entry) {
        try {
            StudioCalls.body(service.publishMyEntry(entry.getId()));
            notifySuccess(I18n.t("edyra.studio.diary.published"));
            reload();
        } catch (RuntimeException failure) {
            notifyFailure(failure);
        }
    }

    private void withdraw(TeacherLessonDeliveryDto entry) {
        new StudioReasonDialog("edyra.studio.diary.withdraw", "edyra.studio.diary.withdraw.help",
                reason -> StudioCalls.body(service.withdrawMyEntry(entry.getId(),
                        new eu.isygoit.dto.data.TeacherReasonDto(reason))),
                () -> {
                    notifySuccess(I18n.t("edyra.studio.diary.withdrawn"));
                    reload();
                }).open();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav.lesson-diary");
    }
}
