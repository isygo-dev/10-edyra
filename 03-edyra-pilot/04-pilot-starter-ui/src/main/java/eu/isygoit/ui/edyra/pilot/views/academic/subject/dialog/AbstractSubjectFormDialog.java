package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectForLevelDto;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectView;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared form of the subject create/update dialogs. Two tabs:
 * <ol>
 *   <li><b>Catalogue</b> — {@code code} (read-only), {@code name},
 *       {@code category} (SUBCAT annex picker), {@code status},
 *       {@code description}.</li>
 *   <li><b>Levels</b> — one row per {@link SchoolLevelMinDto} with editable
 *       {@code weeklyHours} / {@code coefficient}. A row is considered
 *       "taught" when <b>both</b> are filled; those rows become the
 *       {@link SubjectDto#getSubjectForLevels()} list on save. A row with one
 *       field only is rejected at save.</li>
 * </ol>
 *
 * <p>The {@code category} picker is fed from the {@code SUBCAT} annex table
 * via {@link AnnexPickers} — the same pattern used by staff's
 * {@code staffCategory} / {@code jobTitle} / {@code grade}. A brand-new value
 * typed by the user is persisted to the annex with the current UI language,
 * and its code is stored on {@code Subject.category}.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
abstract class AbstractSubjectFormDialog extends AbstractEditionDialog {

    private static final SchoolLevelServiceApi LEVEL_SERVICE =
            SpringContextUtil.getBean(SchoolLevelServiceApi.class);

    final SubjectView parentView;
    final SubjectServiceApi service;
    private final AnnexServiceApi annexService;
    private final String messagePrefix;

    /* ── catalogue tab ─────────────────────────────────────────────── */
    TextField codeField;
    TextField nameField;
    ComboBox<String> categoryField;
    ComboBox<IEnumSubjectStatus.Types> statusCombo;
    TextArea descriptionField;

    /* ── levels tab ────────────────────────────────────────────────── */
    Grid<SubjectForLevelDto> levelsGrid;
    List<SubjectForLevelDto> levelRows = new ArrayList<>();
    SubjectTeachingRequirementsEditor requirementsEditor;
    private List<SchoolLevelMinDto> availableLevels;

    AbstractSubjectFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              SubjectView parentView,
                              SubjectServiceApi service,
                              AnnexServiceApi annexService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.annexService = annexService;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract SubjectDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(SubjectDto dto);

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        // Pre-seed level rows from every available school level — even for a
        // new subject, so the grid renders consistently and the user only
        // fills in the levels where the subject is actually taught.
        seedLevelRows();

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("subject.tab.catalogue")), buildCatalogueTab());
        tabs.add(new Tab(I18n.t("subject.tab.levels")), buildLevelsTab());
        requirementsEditor = new SubjectTeachingRequirementsEditor(false);
        tabs.add(new Tab(I18n.t("subject.timetable.requirements.title")), requirementsEditor);
        nameField.addValueChangeListener(event ->
                requirementsEditor.setSubject(event.getValue(), codeField.getValue()));
        requirementsEditor.setSubject(nameField.getValue(), codeField.getValue());
        add(tabs);
    }

    private Component buildCatalogueTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("subject.section.catalogue"), VaadinIcon.BOOK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("subject.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        nameField = new TextField(I18n.t("subject.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("subject.field.name.placeholder"));
        nameField.setWidthFull();

        // SUBCAT annex picker — brand-new values are persisted to the annex
        // with the current UI language (see AnnexPickers).
        categoryField = AnnexPickers.picker(
                "subject.field.category", "SUBCAT",
                annexService, AnnexPickers.currentLanguage());
        categoryField.setRequired(true);
        categoryField.setRequiredIndicatorVisible(true);
        categoryField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("subject.field.status"));
        statusCombo.setItems(IEnumSubjectStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("subject.status." + status.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("subject.field.description")));
        descriptionField.setMaxLength(500);

        form.add(codeField, nameField);
        form.add(categoryField, statusCombo);
        form.add(descriptionField, 2);

        section.add(form);
        return section;
    }

    private Component buildLevelsTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("subject.section.levels"), VaadinIcon.LEVEL_UP);

        section.add(PilotDialogLayout.help(I18n.t("subject.field.levels.help")));

        levelsGrid = new Grid<>();
        levelsGrid.setWidthFull();
        levelsGrid.addColumn(SubjectForLevelDto::getSchoolLevelName)
                .setHeader(I18n.t("subject.field.level"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);

        levelsGrid.addComponentColumn(row -> {
            IntegerField hours = new IntegerField();
            hours.setMin(0);
            hours.setMax(40);
            hours.setStepButtonsVisible(true);
            hours.setValue(row.getWeeklyHours());
            hours.setWidthFull();
            hours.addValueChangeListener(e -> row.setWeeklyHours(e.getValue()));
            return hours;
        }).setHeader(I18n.t("subject.field.weekly.hours")).setWidth("160px");

        levelsGrid.addComponentColumn(row -> {
            IntegerField coeff = new IntegerField();
            coeff.setMin(1);
            coeff.setMax(10);
            coeff.setStepButtonsVisible(true);
            coeff.setValue(row.getCoefficient());
            coeff.setWidthFull();
            coeff.addValueChangeListener(e -> row.setCoefficient(e.getValue()));
            return coeff;
        }).setHeader(I18n.t("subject.field.coefficient")).setWidth("160px");

        levelsGrid.setItems(levelRows);

        section.add(levelsGrid);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills the form from an existing subject.
     */
    final void fillFrom(SubjectDto dto) {
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        requirementsEditor.setSubject(dto.getName(), dto.getCode());
        requirementsEditor.loadForSubject(dto.getCode());

        // Annex-backed picker — a stored value not in the current list is
        // appended so it stays visible and round-trips on save.
        AnnexPickers.select(categoryField, dto.getCategory());

        statusCombo.setValue(dto.getStatus());
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");

        // Merge the DTO's per-level rows over the seeded rows. Any level not
        // in the DTO keeps its empty row so the user can add it in one place.
        Map<String, SubjectForLevelDto> existing = new HashMap<>();
        if (dto.getSubjectForLevels() != null) {
            for (SubjectForLevelDto sfl : dto.getSubjectForLevels()) {
                if (sfl != null && sfl.getSchoolLevel() != null) {
                    existing.put(sfl.getSchoolLevel(), sfl);
                }
            }
        }
        levelRows.clear();
        for (SchoolLevelMinDto level : loadLevels()) {
            SubjectForLevelDto row = existing.get(level.getCode());
            if (row == null) {
                row = SubjectForLevelDto.builder()
                        .schoolLevel(level.getCode())
                        .schoolLevelName(level.getName())
                        .build();
            } else if (row.getSchoolLevelName() == null || row.getSchoolLevelName().isBlank()) {
                row.setSchoolLevelName(level.getName());
            }
            levelRows.add(row);
        }
        if (levelsGrid != null) {
            levelsGrid.getDataProvider().refreshAll();
        }
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     * Only rows with both {@code weeklyHours} and {@code coefficient} filled are kept.
     */
    private void applyTo(SubjectDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setCategory(categoryField.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setDescription(descriptionField.getValue());

        List<SubjectForLevelDto> taught = new ArrayList<>();
        for (SubjectForLevelDto row : levelRows) {
            if (row.getWeeklyHours() != null && row.getCoefficient() != null) {
                taught.add(row);
            }
        }
        dto.setSubjectForLevels(taught);
    }

    private boolean isValid() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("subject.error.name.required"));
            return false;
        }
        if (categoryField.getValue() == null || categoryField.getValue().isBlank()) {
            append(I18n.t("subject.error.category.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("subject.error.status.required"));
            return false;
        }
        for (SubjectForLevelDto row : levelRows) {
            boolean hasHours = row.getWeeklyHours() != null;
            boolean hasCoeff = row.getCoefficient() != null;
            if (hasHours != hasCoeff) {
                append(I18n.t("subject.error.level.incomplete",
                        row.getSchoolLevelName() != null ? row.getSchoolLevelName() : row.getSchoolLevel()));
                return false;
            }
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Lookup helpers
     * ══════════════════════════════════════════════════════════════ */

    private void seedLevelRows() {
        levelRows.clear();
        for (SchoolLevelMinDto level : loadLevels()) {
            levelRows.add(SubjectForLevelDto.builder()
                    .schoolLevel(level.getCode())
                    .schoolLevelName(level.getName())
                    .build());
        }
    }

    private List<SchoolLevelMinDto> loadLevels() {
        if (availableLevels != null) return availableLevels;
        try {
            var response = LEVEL_SERVICE.findAllList();
            availableLevels = (response != null && response.getBody() != null)
                    ? response.getBody()
                    : List.of();
        } catch (Exception e) {
            log.warn("Cannot load school levels for the subject form", e);
            availableLevels = List.of();
        }
        return availableLevels;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }
        String requirementError = requirementsEditor.validationError();
        if (requirementError != null) {
            append(requirementError);
            return false;
        }

        parentView.showLoading(true);
        try {
            SubjectDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            requirementsEditor.setSubject(dto.getName(), dto.getCode());
            try {
                requirementsEditor.persistForSubject(dto.getCode());
            } catch (Exception exception) {
                log.error("Failed to save timetable requirements for subject {}", dto.getCode(), exception);
                append(I18n.t("subject.timetable.requirements.save.error", exception.getMessage()));
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}