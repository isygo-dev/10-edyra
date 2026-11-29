package eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.RecipientGroupView;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Shared form of the recipient-group create/update dialogs.
 *
 * <p>Cascading shape:
 * <ul>
 *   <li>{@code kind = CUSTOM_EMAIL} → {@code scope = ALL} forced;
 *       {@code emails} becomes an editable free-text chip field;
 *       level / class / school-year pickers hidden.</li>
 *   <li>{@code kind ∈ {STUDENT, PARENT, STAFF}} → {@code scope ∈ {ALL, LEVEL,
 *       CLASS}}; {@code emails} hidden; exactly one of the level or class
 *       pickers visible based on {@code scope}. The <b>school year</b> picker
 *       is shown and required for both LEVEL and CLASS scopes — it pins the
 *       audience to a specific academic year.</li>
 * </ul>
 *
 * <p><b>Auto-generated name.</b> {@code name} is optional: when left blank,
 * the group name is derived from the targeting configuration
 * ({@link #generateName()}) at save time. A live preview of that generated
 * name is shown as the field's helper text while the targeting changes, so the
 * user always knows what will be stored. When the user types a name, the
 * generated one is ignored.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
abstract class AbstractRecipientGroupFormDialog extends AbstractEditionDialog {

    private static final List<IEnumAudienceScope.Types> ENTITY_SCOPES = List.of(
            IEnumAudienceScope.Types.ALL,
            IEnumAudienceScope.Types.LEVEL,
            IEnumAudienceScope.Types.CLASS
    );
    private static final List<IEnumAudienceScope.Types> CUSTOM_SCOPES =
            List.of(IEnumAudienceScope.Types.ALL);

    final RecipientGroupView parentView;
    final RecipientGroupServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;
    private final SchoolYearServiceApi schoolYearService;
    private final String messagePrefix;

    /* ── identity ─────────────────────────────────────────────────── */
    TextField nameField;
    TextArea descriptionField;

    /* ── targeting ───────────────────────────────────────────────── */
    ComboBox<IEnumRecipientKind.Types> kindCombo;
    ComboBox<IEnumAudienceScope.Types> scopeCombo;
    MultiSelectComboBox<SchoolLevelMinDto> schoolLevelsPicker;
    MultiSelectComboBox<SchoolClassMinDto> schoolClassesPicker;
    ComboBox<SchoolYearMinDto> schoolYearPicker;
    MultiSelectComboBox<String> emailsField;

    AbstractRecipientGroupFormDialog(String title,
                                     Runnable onSuccess,
                                     String messagePrefix,
                                     RecipientGroupView parentView,
                                     RecipientGroupServiceApi service,
                                     SchoolLevelServiceApi levelService,
                                     SchoolClassServiceApi classService,
                                     SchoolYearServiceApi schoolYearService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.levelService = levelService;
        this.classService = classService;
        this.schoolYearService = schoolYearService;
    }

    private static String label(String code, String name) {
        if (name != null && !name.isBlank()) return name;
        return code == null ? "" : code;
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    abstract RecipientGroupDto target();

    abstract Long persist(RecipientGroupDto dto);

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildIdentitySection(), buildTargetingSection());
        add(root);

        kindCombo.addValueChangeListener(e -> {
            onKindChanged(e.getValue());
            updateNamePreview();
        });
        scopeCombo.addValueChangeListener(e -> {
            updateAudienceVisibility();
            updateNamePreview();
        });

        // Targeting pickers affect the generated name too — refresh the
        // preview as they change so the user sees it live.
        schoolLevelsPicker.addValueChangeListener(e -> updateNamePreview());
        schoolClassesPicker.addValueChangeListener(e -> updateNamePreview());
        schoolYearPicker.addValueChangeListener(e -> updateNamePreview());
        emailsField.addValueChangeListener(e -> updateNamePreview());

        // Clearing / re-typing the name switches the helper text between the
        // preview and the "leave blank" hint.
        nameField.addValueChangeListener(e -> updateNamePreview());
        updateNamePreview();
    }

    /* ══════════════════════════════════════════════════════════════
     * Cascade
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildIdentitySection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("recipient.group.dialog.section.identity"), VaadinIcon.USERS);
        FormLayout form = StudioDialogLayout.responsiveForm();

        // Name is optional — when blank, generateName() derives it from the
        // targeting configuration on save. The helper text (see
        // updateNamePreview()) shows the generated value live.
        nameField = new TextField(I18n.t("recipient.group.field.name"));
        nameField.setRequired(false);
        nameField.setRequiredIndicatorVisible(false);
        nameField.setPlaceholder(I18n.t("recipient.group.field.name.optional.placeholder"));
        nameField.setClearButtonVisible(true);
        nameField.setWidthFull();

        descriptionField = StudioDialogLayout.tall(new TextArea(I18n.t("recipient.group.field.description")));
        descriptionField.setMaxLength(500);

        form.add(nameField);
        form.add(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildTargetingSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("recipient.group.dialog.section.targeting"), VaadinIcon.FILTER);
        FormLayout form = StudioDialogLayout.responsiveForm();

        kindCombo = new ComboBox<>(I18n.t("recipient.group.field.kind"));
        kindCombo.setItems(IEnumRecipientKind.Types.values());
        kindCombo.setItemLabelGenerator(k -> I18n.t("recipient.group.kind." + k.name()));
        kindCombo.setRequired(true);
        kindCombo.setRequiredIndicatorVisible(true);
        kindCombo.setWidthFull();

        scopeCombo = new ComboBox<>(I18n.t("recipient.group.field.scope"));
        scopeCombo.setItemLabelGenerator(s -> I18n.t("recipient.group.scope." + s.name()));
        scopeCombo.setRequired(true);
        scopeCombo.setRequiredIndicatorVisible(true);
        scopeCombo.setWidthFull();

        /* ── levels picker ────────────────────────────────────────── */
        schoolLevelsPicker = new MultiSelectComboBox<>(I18n.t("recipient.group.field.school.levels"));
        schoolLevelsPicker.setItems(loadSchoolLevels());
        schoolLevelsPicker.setItemLabelGenerator(l -> label(l.getCode(), l.getName()));
        schoolLevelsPicker.setPlaceholder(I18n.t("recipient.group.field.school.levels.placeholder"));
        schoolLevelsPicker.setWidthFull();
        schoolLevelsPicker.setVisible(false);

        /* ── classes picker ───────────────────────────────────────── */
        schoolClassesPicker = new MultiSelectComboBox<>(I18n.t("recipient.group.field.school.classes"));
        schoolClassesPicker.setItems(loadSchoolClasses());
        schoolClassesPicker.setItemLabelGenerator(c -> label(c.getCode(), c.getName()));
        schoolClassesPicker.setPlaceholder(I18n.t("recipient.group.field.school.classes.placeholder"));
        schoolClassesPicker.setWidthFull();
        schoolClassesPicker.setVisible(false);

        /* ── school year picker (single select, required for LEVEL/CLASS) */
        schoolYearPicker = new ComboBox<>(I18n.t("recipient.group.field.school.year"));
        schoolYearPicker.setItems(loadSchoolYears());
        schoolYearPicker.setItemLabelGenerator(y -> label(y.getCode(), y.getName()));
        schoolYearPicker.setPlaceholder(I18n.t("recipient.group.field.school.year.placeholder"));
        schoolYearPicker.setClearButtonVisible(true);
        schoolYearPicker.setRequired(true);
        schoolYearPicker.setWidthFull();
        schoolYearPicker.setVisible(false);

        /* ── emails picker — free text ────────────────────────────── */
        emailsField = new MultiSelectComboBox<>(I18n.t("recipient.group.field.emails"));
        emailsField.setAllowCustomValue(true);
        emailsField.setItemLabelGenerator(e -> e);
        emailsField.setPlaceholder(I18n.t("recipient.group.field.emails.placeholder"));
        emailsField.setWidthFull();
        emailsField.setVisible(false);
        emailsField.addCustomValueSetListener(event -> {
            String email = event.getDetail() == null ? "" : event.getDetail().trim();
            if (email.isEmpty() || !email.contains("@")) return;
            Set<String> selected = new LinkedHashSet<>(
                    emailsField.getValue() == null ? Set.of() : emailsField.getValue());
            selected.add(email);
            Set<String> items = new LinkedHashSet<>(
                    emailsField.getListDataView().getItems().toList());
            items.add(email);
            emailsField.setItems(items);
            emailsField.setValue(selected);
        });

        form.add(kindCombo, scopeCombo);
        form.add(schoolLevelsPicker, schoolYearPicker);
        form.add(schoolClassesPicker, 2);
        form.add(emailsField, 2);

        section.add(StudioDialogLayout.help(I18n.t("recipient.group.field.targeting.help")));
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * Lookup
     * ══════════════════════════════════════════════════════════════ */

    private void onKindChanged(IEnumRecipientKind.Types kind) {
        if (kind == null) return;

        if (kind == IEnumRecipientKind.Types.CUSTOM_EMAIL) {
            scopeCombo.setItems(CUSTOM_SCOPES);
            scopeCombo.setValue(IEnumAudienceScope.Types.ALL);
            schoolLevelsPicker.clear();
            schoolClassesPicker.clear();
            schoolYearPicker.clear();
        } else {
            scopeCombo.setItems(ENTITY_SCOPES);
            if (scopeCombo.getValue() == null
                    || scopeCombo.getValue() == IEnumAudienceScope.Types.ALL) {
                scopeCombo.setValue(IEnumAudienceScope.Types.ALL);
            }
            emailsField.clear();
        }
        updateAudienceVisibility();
    }

    private void updateAudienceVisibility() {
        IEnumRecipientKind.Types kind = kindCombo.getValue();
        IEnumAudienceScope.Types scope = scopeCombo.getValue();

        boolean isCustom = kind == IEnumRecipientKind.Types.CUSTOM_EMAIL;
        boolean isLevel = !isCustom && scope == IEnumAudienceScope.Types.LEVEL;
        boolean isClass = !isCustom && scope == IEnumAudienceScope.Types.CLASS;

        schoolLevelsPicker.setVisible(isLevel);
        schoolClassesPicker.setVisible(isClass);
        // School year is part of the targeting for both level-scoped and
        // class-scoped groups — it pins the audience to a specific year.
        schoolYearPicker.setVisible(isLevel || isClass);
        schoolYearPicker.setRequiredIndicatorVisible(isLevel || isClass);
        emailsField.setVisible(isCustom);
    }

    private List<SchoolLevelMinDto> loadSchoolLevels() {
        if (levelService == null) return List.of();
        try {
            var resp = levelService.findAllList();
            return resp != null && resp.getBody() != null ? resp.getBody() : List.of();
        } catch (Exception e) {
            log.warn("Cannot load school levels for the recipient-group form", e);
            return List.of();
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Name generation
     * ══════════════════════════════════════════════════════════════ */

    private List<SchoolClassMinDto> loadSchoolClasses() {
        if (classService == null) return List.of();
        try {
            var resp = classService.findAllList();
            return resp != null && resp.getBody() != null ? resp.getBody() : List.of();
        } catch (Exception e) {
            log.warn("Cannot load school classes for the recipient-group form", e);
            return List.of();
        }
    }

    private List<SchoolYearMinDto> loadSchoolYears() {
        if (schoolYearService == null) return List.of();
        try {
            var resp = schoolYearService.findAllList();
            return resp != null && resp.getBody() != null ? resp.getBody() : List.of();
        } catch (Exception e) {
            log.warn("Cannot load school years for the recipient-group form", e);
            return List.of();
        }
    }

    /**
     * Builds a readable group name from the current targeting selection.
     *
     * <p>Shapes:
     * <ul>
     *   <li>{@code CUSTOM_EMAIL} → {@code "Emails personnalisés (3 destinataire(s))"}</li>
     *   <li>entity kind + {@code ALL} → {@code "Étudiants — Tous"}</li>
     *   <li>entity kind + {@code LEVEL} → {@code "Étudiants — Niveau: Primaire, Collège (2024-2025)"}</li>
     *   <li>entity kind + {@code CLASS} → {@code "Étudiants — Classe: CP-A, CP-B (2024-2025)"}</li>
     * </ul>
     *
     * <p>Missing pieces render as {@code "-"} so the preview stays informative
     * while the user is still filling the form.
     *
     * @return the generated name, or {@code null} if {@code kind} is unset.
     */
    private String generateName() {
        IEnumRecipientKind.Types kind = kindCombo.getValue();
        if (kind == null) return null;

        String kindLabel = I18n.t("recipient.group.kind." + kind.name());

        // Custom-email groups: derive the count from the chip field.
        if (kind == IEnumRecipientKind.Types.CUSTOM_EMAIL) {
            int count = emailsField.getValue() == null ? 0 : emailsField.getValue().size();
            return I18n.t("recipient.group.generated.name.custom", kindLabel, count);
        }

        IEnumAudienceScope.Types scope = scopeCombo.getValue();
        String scopeLabel = scope == null
                ? ""
                : I18n.t("recipient.group.scope." + scope.name());

        // All-scope: kind + scope label only.
        if (scope == null || scope == IEnumAudienceScope.Types.ALL) {
            return I18n.t("recipient.group.generated.name.all", kindLabel, scopeLabel);
        }

        // Level / class-scope: kind + scope + items + year.
        String items = "-";
        if (scope == IEnumAudienceScope.Types.LEVEL) {
            Set<SchoolLevelMinDto> levels = schoolLevelsPicker.getValue();
            if (levels != null && !levels.isEmpty()) {
                items = levels.stream()
                        .map(l -> label(l.getCode(), l.getName()))
                        .collect(Collectors.joining(", "));
            }
        } else if (scope == IEnumAudienceScope.Types.CLASS) {
            Set<SchoolClassMinDto> classes = schoolClassesPicker.getValue();
            if (classes != null && !classes.isEmpty()) {
                items = classes.stream()
                        .map(c -> label(c.getCode(), c.getName()))
                        .collect(Collectors.joining(", "));
            }
        }

        SchoolYearMinDto year = schoolYearPicker.getValue();
        String yearLabel = year == null ? "-" : label(year.getCode(), year.getName());

        return I18n.t("recipient.group.generated.name.scoped",
                kindLabel, scopeLabel, items, yearLabel);
    }

    /**
     * Refreshes the name field's helper text:
     * <ul>
     *   <li>name filled → the "leave blank to auto-generate" hint;</li>
     *   <li>name blank, generated available → live preview;</li>
     *   <li>name blank, nothing to generate yet → the hint.</li>
     * </ul>
     */
    private void updateNamePreview() {
        if (nameField == null) return;

        String current = nameField.getValue();
        if (current != null && !current.isBlank()) {
            nameField.setHelperText(I18n.t("recipient.group.field.name.optional.hint"));
            return;
        }
        String generated = generateName();
        if (generated != null && !generated.isBlank()) {
            nameField.setHelperText(
                    I18n.t("recipient.group.field.name.generated.preview", generated));
        } else {
            nameField.setHelperText(I18n.t("recipient.group.field.name.optional.hint"));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO ↔ form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(RecipientGroupDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");

        kindCombo.setValue(dto.getKind());
        if (dto.getScope() != null) {
            scopeCombo.setValue(dto.getScope());
        }

        if (dto.getKind() == IEnumRecipientKind.Types.CUSTOM_EMAIL) {
            Set<String> emails = new LinkedHashSet<>(dto.getEmails() == null
                    ? List.of() : dto.getEmails());
            emailsField.setItems(emails);
            emailsField.setValue(emails);
        }

        if (dto.getScope() == IEnumAudienceScope.Types.LEVEL) {
            List<SchoolLevelMinDto> all = schoolLevelsPicker.getListDataView().getItems().toList();
            List<String> codes = dto.getSchoolLevels() == null ? List.of() : dto.getSchoolLevels();
            Map<String, SchoolLevelMinDto> byCode = new LinkedHashMap<>();
            all.forEach(l -> byCode.put(l.getCode(), l));
            codes.forEach(code -> byCode.computeIfAbsent(code,
                    c -> SchoolLevelMinDto.builder().code(c).name(c).build()));
            schoolLevelsPicker.setItems(new ArrayList<>(byCode.values()));
            schoolLevelsPicker.select(codes.stream()
                    .map(byCode::get)
                    .filter(Objects::nonNull)
                    .toList());
        }

        if (dto.getScope() == IEnumAudienceScope.Types.CLASS) {
            List<SchoolClassMinDto> all = schoolClassesPicker.getListDataView().getItems().toList();
            List<String> codes = dto.getSchoolClasses() == null ? List.of() : dto.getSchoolClasses();
            Map<String, SchoolClassMinDto> byCode = new LinkedHashMap<>();
            all.forEach(c -> byCode.put(c.getCode(), c));
            codes.forEach(code -> byCode.computeIfAbsent(code,
                    c -> SchoolClassMinDto.builder().code(c).name(c).build()));
            schoolClassesPicker.setItems(new ArrayList<>(byCode.values()));
            schoolClassesPicker.select(codes.stream()
                    .map(byCode::get)
                    .filter(Objects::nonNull)
                    .toList());
        }

        // School year: select the stored code; keep legacy / unknown codes
        // visible by appending a synthetic item.
        selectSchoolYear(dto.getSchoolYear());

        updateAudienceVisibility();
        updateNamePreview();
    }

    private void selectSchoolYear(String code) {
        if (code == null || code.isBlank()) {
            schoolYearPicker.clear();
            return;
        }
        SchoolYearMinDto match = schoolYearPicker.getListDataView().getItems()
                .filter(y -> code.equals(y.getCode()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            match = SchoolYearMinDto.builder().code(code).name(code).build();
            List<SchoolYearMinDto> items = new ArrayList<>(
                    schoolYearPicker.getListDataView().getItems().toList());
            items.add(match);
            schoolYearPicker.setItems(items);
        }
        schoolYearPicker.setValue(match);
    }

    private void applyTo(RecipientGroupDto dto) {
        // Name: keep the user's value if any; otherwise derive it from the
        // targeting configuration (the form made the field optional).
        String name = nameField.getValue() == null ? null : nameField.getValue().trim();
        if (name == null || name.isBlank()) {
            name = generateName();
        }
        dto.setName(name);

        dto.setDescription(blankToNull(descriptionField.getValue()));
        dto.setKind(kindCombo.getValue());
        dto.setScope(scopeCombo.getValue());

        IEnumRecipientKind.Types kind = kindCombo.getValue();
        IEnumAudienceScope.Types scope = scopeCombo.getValue();

        if (kind == IEnumRecipientKind.Types.CUSTOM_EMAIL) {
            Set<String> selected = emailsField.getValue() == null ? Set.of() : emailsField.getValue();
            dto.setEmails(new ArrayList<>(selected));
            dto.setSchoolLevels(List.of());
            dto.setSchoolClasses(List.of());
            dto.setSchoolYear(null);
        } else if (scope == IEnumAudienceScope.Types.LEVEL) {
            dto.setSchoolLevels(schoolLevelsPicker.getValue() == null ? List.of()
                    : schoolLevelsPicker.getValue().stream()
                    .map(SchoolLevelMinDto::getCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
            dto.setSchoolClasses(List.of());
            dto.setEmails(List.of());
            dto.setSchoolYear(selectedSchoolYearCode());
        } else if (scope == IEnumAudienceScope.Types.CLASS) {
            dto.setSchoolClasses(schoolClassesPicker.getValue() == null ? List.of()
                    : schoolClassesPicker.getValue().stream()
                    .map(SchoolClassMinDto::getCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
            dto.setSchoolLevels(List.of());
            dto.setEmails(List.of());
            dto.setSchoolYear(selectedSchoolYearCode());
        } else {
            dto.setSchoolLevels(List.of());
            dto.setSchoolClasses(List.of());
            dto.setEmails(List.of());
            dto.setSchoolYear(null);
        }
    }

    private String selectedSchoolYearCode() {
        SchoolYearMinDto year = schoolYearPicker.getValue();
        return year == null ? null : year.getCode();
    }

    private boolean isValid() {
        // `name` is optional — auto-generated from the targeting on save.
        if (kindCombo.getValue() == null) {
            append(I18n.t("recipient.group.error.kind.required"));
            return false;
        }
        if (scopeCombo.getValue() == null) {
            append(I18n.t("recipient.group.error.scope.required"));
            return false;
        }

        if (kindCombo.getValue() == IEnumRecipientKind.Types.CUSTOM_EMAIL) {
            Set<String> emails = emailsField.getValue();
            if (emails == null || emails.isEmpty()) {
                append(I18n.t("recipient.group.error.emails.required"));
                return false;
            }
        } else if (scopeCombo.getValue() == IEnumAudienceScope.Types.LEVEL) {
            if (schoolLevelsPicker.getValue() == null || schoolLevelsPicker.getValue().isEmpty()) {
                append(I18n.t("recipient.group.error.levels.required"));
                return false;
            }
            if (schoolYearPicker.getValue() == null) {
                append(I18n.t("recipient.group.error.school.year.required"));
                return false;
            }
        } else if (scopeCombo.getValue() == IEnumAudienceScope.Types.CLASS) {
            if (schoolClassesPicker.getValue() == null || schoolClassesPicker.getValue().isEmpty()) {
                append(I18n.t("recipient.group.error.classes.required"));
                return false;
            }
            if (schoolYearPicker.getValue() == null) {
                append(I18n.t("recipient.group.error.school.year.required"));
                return false;
            }
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;

        parentView.showLoading(true);
        try {
            RecipientGroupDto dto = target();
            applyTo(dto);

            Long id = persist(dto);
            if (id == null) return false;

            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            log.error("Error saving recipient group", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}