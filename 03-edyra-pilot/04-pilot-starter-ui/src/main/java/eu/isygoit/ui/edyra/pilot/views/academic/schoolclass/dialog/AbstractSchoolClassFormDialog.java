package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.dto.data.SchoolSectionMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.SchoolClassView;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Shared form of the school class create/update dialogs: every editable
 * {@link SchoolClassDto} field is declared here once, in a single plain form.
 * {@code id} is never shown, {@code code} is always read-only (assigned by the
 * server) and {@code studentCount} / the level and year references are
 * server-managed (shown in the details dialog only). Subclasses only decide how
 * the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractSchoolClassFormDialog extends AbstractEditionDialog {

    final SchoolClassView parentView;
    final SchoolClassServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolYearServiceApi yearService;
    private final SchoolSectionServiceApi sectionService;
    private final String messagePrefix;

    TextField codeField;
    TextField nameField;
    ComboBox<SchoolLevelMinDto> levelCombo;
    ComboBox<SchoolYearMinDto> schoolYearCombo;
    ComboBox<String> sectionCombo;
    ComboBox<RoomMinDto> homeRoomCombo;
    IntegerField maxStudentsField;
    ComboBox<IEnumClassStatus.Types> statusCombo;
    TextArea descriptionField;

    /**
     * School years offered by {@link #schoolYearCombo} (empty when the lookup returned nothing).
     */
    List<SchoolYearMinDto> years = Collections.emptyList();

    /**
     * Sections the picker can resolve into a label. The combo stores the section
     * {@code code} only — this list is used to render {@code name (code)}.
     */
    List<SchoolSectionMinDto> sections = Collections.emptyList();

    AbstractSchoolClassFormDialog(String title,
                                  Runnable onSuccess,
                                  String messagePrefix,
                                  SchoolClassView parentView,
                                  SchoolClassServiceApi service,
                                  SchoolLevelServiceApi levelService,
                                  SchoolYearServiceApi yearService,
                                  SchoolSectionServiceApi sectionService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.levelService = levelService;
        this.yearService = yearService;
        this.sectionService = sectionService;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract SchoolClassDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(SchoolClassDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);
        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("school.class.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        nameField = new TextField(I18n.t("school.class.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("school.class.field.name.placeholder"));
        nameField.setWidthFull();

        // Level - loaded via SchoolLevelServiceApi.findAllList()
        levelCombo = new ComboBox<>(I18n.t("school.class.field.level"));
        List<SchoolLevelMinDto> levels = levelService.findAllList().getBody();
        levelCombo.setItems(levels != null ? levels : Collections.emptyList());
        levelCombo.setItemLabelGenerator(this::levelLabel);
        levelCombo.setRequired(true);
        levelCombo.setRequiredIndicatorVisible(true);
        levelCombo.setWidthFull();

        // School year - loaded via SchoolYearServiceApi.findAllList()
        schoolYearCombo = new ComboBox<>(I18n.t("school.class.field.school.year"));
        List<SchoolYearMinDto> loadedYears = yearService.findAllList().getBody();
        years = loadedYears != null ? loadedYears : Collections.emptyList();
        schoolYearCombo.setItems(years);
        schoolYearCombo.setItemLabelGenerator(this::yearLabel);
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setRequiredIndicatorVisible(true);
        schoolYearCombo.setWidthFull();

        // Section - the combo stores the section code; the labels are resolved from SchoolSectionMinDto.
        sectionCombo = new ComboBox<>(I18n.t("school.class.field.section"));
        List<SchoolSectionMinDto> loadedSections = sectionService.findAllList().getBody();
        sections = loadedSections != null
                ? loadedSections.stream()
                .sorted(Comparator.comparing(
                        SchoolSectionMinDto::getCode,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList()
                : Collections.emptyList();
        sectionCombo.setItems(sections.stream().map(SchoolSectionMinDto::getCode).toList());
        sectionCombo.setItemLabelGenerator(this::sectionCodeLabel);
        sectionCombo.setPlaceholder(I18n.t("school.class.field.section.placeholder"));
        sectionCombo.setClearButtonVisible(true);
        sectionCombo.setWidthFull();

        homeRoomCombo = new ComboBox<>(I18n.t("school.class.field.homeRoom"));
        List<RoomMinDto> rooms = SpringContextUtil.getBean(RoomServiceApi.class).findAllList().getBody();
        homeRoomCombo.setItems(rooms == null ? Collections.emptyList() : rooms);
        homeRoomCombo.setItemLabelGenerator(room -> room.getName() == null
                ? room.getCode() : room.getName() + " (" + room.getCode() + ")");
        homeRoomCombo.setClearButtonVisible(true);
        homeRoomCombo.setWidthFull();

        maxStudentsField = new IntegerField(I18n.t("school.class.field.max.students"));
        maxStudentsField.setMin(1);
        maxStudentsField.setMax(45);
        maxStudentsField.setStepButtonsVisible(true);
        maxStudentsField.setRequired(true);
        maxStudentsField.setRequiredIndicatorVisible(true);
        maxStudentsField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("school.class.field.status"));
        statusCombo.setItems(IEnumClassStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("school.class.status." + s.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("school.class.field.description")));
        descriptionField.setMaxLength(500);

        form.add(codeField, nameField, levelCombo, schoolYearCombo, sectionCombo, homeRoomCombo,
                maxStudentsField, statusCombo, descriptionField);
        form.setColspan(descriptionField, 2);
        add(form);
    }

    /**
     * Fills the form from an existing class.
     */
    final void fillFrom(SchoolClassDto dto) {
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        selectByCode(levelCombo, dto.getSchoolLevel(), SchoolLevelMinDto::getCode);
        selectByCode(schoolYearCombo, dto.getSchoolYear(), SchoolYearMinDto::getCode);
        setSectionCode(dto.getSection());
        selectByCode(homeRoomCombo, dto.getHomeRoom(), RoomMinDto::getCode);
        maxStudentsField.setValue(dto.getMaxStudents());
        statusCombo.setValue(dto.getStatus());
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
    }

    /**
     * Select the combo item whose business code matches the write-side code.
     */
    private <T> void selectByCode(ComboBox<T> combo, String code, Function<T, String> codeExtractor) {
        if (code == null) return;
        combo.getListDataView().getItems()
                .filter(item -> code.equals(codeExtractor.apply(item)))
                .findFirst()
                .ifPresent(combo::setValue);
    }

    /**
     * Selects the section by its business code. Legacy values (free-text codes
     * that predate the {@code SchoolSection} table) are appended to the items so
     * they stay visible and preserved on save.
     */
    private void setSectionCode(String code) {
        if (code == null || code.isBlank()) {
            sectionCombo.setValue(null);
            return;
        }
        List<String> codes = new ArrayList<>(sectionCombo.getListDataView().getItems().toList());
        if (!codes.contains(code)) {
            codes.add(code);
            sectionCombo.setItems(codes);
        }
        sectionCombo.setValue(code);
    }

    /**
     * Copies the form values into the DTO ({@code id}, {@code code} and {@code studentCount} are left untouched).
     */
    private void applyTo(SchoolClassDto dto) {
        dto.setName(nameField.getValue().trim());
        // write-side business codes - required for persistence
        dto.setSchoolLevel(levelCombo.getValue().getCode());
        dto.setSchoolYear(schoolYearCombo.getValue().getCode());
        dto.setSection(sectionCombo.getValue());
        dto.setHomeRoom(homeRoomCombo.getValue() == null ? null : homeRoomCombo.getValue().getCode());
        dto.setMaxStudents(maxStudentsField.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setDescription(descriptionField.getValue());
    }

    private boolean isValid() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("school.class.error.name.required"));
            return false;
        }
        if (levelCombo.getValue() == null) {
            append(I18n.t("school.class.error.level.required"));
            return false;
        }
        if (schoolYearCombo.getValue() == null) {
            append(I18n.t("school.class.error.school.year.required"));
            return false;
        }
        if (maxStudentsField.getValue() == null || maxStudentsField.getValue() < 1) {
            append(I18n.t("school.class.error.max.students.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("school.class.error.status.required"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            SchoolClassDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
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

    /**
     * Renders {@code name (code)} for a section code. Falls back to the raw code
     * when the section is no longer present in the loaded list (legacy value).
     */
    private String sectionCodeLabel(String code) {
        if (code == null || code.isBlank()) return "";
        return sections.stream()
                .filter(s -> code.equals(s.getCode()))
                .findFirst()
                .map(s -> {
                    String name = s.getName() != null ? s.getName() : "";
                    return name.isBlank() ? code : name + " (" + code + ")";
                })
                .orElse(code);
    }

    private String levelLabel(SchoolLevelMinDto level) {
        if (level == null) return "";
        String name = level.getName() != null ? level.getName() : "";
        String code = level.getCode() != null ? level.getCode() : "";
        return code.isBlank() ? name : name + " (" + code + ")";
    }

    private String yearLabel(SchoolYearMinDto year) {
        if (year == null) return "";
        String name = year.getName() != null ? year.getName() : "";
        String code = year.getCode() != null ? year.getCode() : "";
        return name.isBlank() ? code : name + " (" + code + ")";
    }
}