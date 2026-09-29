package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.enums.IEnumParentSituation;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog.CreateParentDialog;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Editable list of {@link StudentParentLinkDto} family units.
 *
 * <p>Each family unit is a card with:
 * <ul>
 *   <li><b>father slot</b> — searchable combo of existing parents, plus a
 *       {@code +} button that opens {@link CreateParentDialog} inline.</li>
 *   <li><b>mother slot</b> — same behaviour.</li>
 *   <li>parental situation</li>
 *   <li>four responsibility selections</li>
 *   <li>free-form notes</li>
 * </ul>
 *
 * <p>Both slots are clearable — leave them blank for single-parent cases.
 */
@Slf4j
public class StudentParentsEditor extends VerticalLayout {

    private final ParentFacadeServiceApi parentService;

    private final VerticalLayout listContainer = new VerticalLayout();
    private final List<UnitCard> units = new ArrayList<>();
    private final List<ComboBox<ParentMinDto>> allParentCombos = new ArrayList<>();
    private final List<ParentMinDto> availableParents = new ArrayList<>();

    public StudentParentsEditor(ParentFacadeServiceApi parentService) {
        this.parentService = parentService;

        setPadding(false);
        setSpacing(true);
        setWidthFull();
        getStyle().set("gap", "12px");

        listContainer.setPadding(false);
        listContainer.setSpacing(true);
        listContainer.setWidthFull();
        listContainer.getStyle().set("gap", "12px");

        Button addBtn = new Button(I18n.t("student.parents.add"), new Icon(VaadinIcon.PLUS));
        addBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        addBtn.addClickListener(e -> addUnit(new StudentParentLinkDto()));

        add(listContainer, addBtn);

        loadParents();
        refreshEmpty();
    }

    /* ══════════════════════════════════════════════════════════════
     * Public API
     * ══════════════════════════════════════════════════════════════ */

    private static String parentLabel(ParentMinDto p) {
        if (p == null) return "";
        String name = ((p.getFirstName() == null ? "" : p.getFirstName()) + " "
                + (p.getLastName() == null ? "" : p.getLastName())).trim();
        String code = p.getCode() == null ? "" : p.getCode();
        if (name.isBlank()) return code;
        return code.isBlank() ? name : name + " (" + code + ")";
    }

    private static ComboBox<IEnumParentSelection.Types> selectionCombo(String label) {
        ComboBox<IEnumParentSelection.Types> cb = new ComboBox<>(label);
        cb.setItems(IEnumParentSelection.Types.values());
        cb.setItemLabelGenerator(s -> I18n.t("parent.selection." + s.name()));
        return cb;
    }

    /* ══════════════════════════════════════════════════════════════
     * Parent loading + refresh
     * ══════════════════════════════════════════════════════════════ */

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    public List<StudentParentLinkDto> getValue() {
        List<StudentParentLinkDto> result = new ArrayList<>();
        for (UnitCard u : units) {
            result.add(u.toDto());
        }
        return result;
    }

    public void setValue(List<StudentParentLinkDto> links) {
        units.clear();
        allParentCombos.clear();
        listContainer.removeAll();

        if (links != null) {
            for (StudentParentLinkDto link : links) {
                if (link != null) addUnit(link);
            }
        }
        refreshEmpty();
    }

    private void loadParents() {
        availableParents.clear();
        try {
            var response = parentService.findAllListFull();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                for (ParentDto p : response.getBody()) {
                    availableParents.add(p);
                }
            }
        } catch (Exception ex) {
            log.warn("Failed to load parent list for the family editor", ex);
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Unit list management
     * ══════════════════════════════════════════════════════════════ */

    private void refreshParentCombos() {
        for (ComboBox<ParentMinDto> cb : allParentCombos) {
            ParentMinDto current = cb.getValue();
            cb.setItems(availableParents);
            if (current != null) {
                availableParents.stream()
                        .filter(p -> Objects.equals(p.getCode(), current.getCode()))
                        .findFirst()
                        .ifPresentOrElse(cb::setValue, () -> cb.setValue(null));
            }
        }
    }

    private ParentMinDto findByCode(String code) {
        if (code == null) return null;
        return availableParents.stream()
                .filter(p -> Objects.equals(p.getCode(), code))
                .findFirst()
                .orElse(null);
    }

    private void addUnit(StudentParentLinkDto dto) {
        UnitCard card = new UnitCard(dto);
        units.add(card);
        listContainer.add(card);
        refreshEmpty();
    }

    /* ══════════════════════════════════════════════════════════════
     * Inline parent creation
     * ══════════════════════════════════════════════════════════════ */

    private void removeUnit(UnitCard card) {
        units.remove(card);
        listContainer.remove(card);
        refreshEmpty();
    }

    /* ══════════════════════════════════════════════════════════════
     * One family unit card
     * ══════════════════════════════════════════════════════════════ */

    private void refreshEmpty() {
        listContainer.getChildren()
                .filter(c -> c.getElement().getClassList().contains("parents-editor__empty"))
                .forEach(listContainer::remove);

        if (units.isEmpty()) {
            Div empty = new Div();
            empty.addClassName("parents-editor__empty");
            empty.getStyle()
                    .set("padding", "14px")
                    .set("border-radius", "10px")
                    .set("border", "1px dashed var(--lumo-contrast-20pct)")
                    .set("color", "var(--lumo-secondary-text-color)")
                    .set("font-size", "13px")
                    .set("text-align", "center");
            empty.setText(I18n.t("student.parents.empty"));
            listContainer.add(empty);
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Small helpers
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Opens {@link CreateParentDialog} with no host view — the created
     * {@link ParentDto} is handed back via the {@code onCreated} consumer
     * and immediately selected in the slot.
     */
    private void openCreateParent(UnitCard card, boolean father) {
        new CreateParentDialog(
                null,
                parentService,
                () -> {
                },
                created -> {
                    availableParents.add(created);
                    refreshParentCombos();
                    if (father) card.selectFather(created);
                    else card.selectMother(created);
                }
        ).open();
    }

    private final class UnitCard extends VerticalLayout {

        private final StudentParentLinkDto backing;

        private final ComboBox<ParentMinDto> fatherCombo;
        private final ComboBox<ParentMinDto> motherCombo;
        private final ComboBox<IEnumParentSituation.Types> situationCombo;
        private final ComboBox<IEnumParentSelection.Types> primaryCombo;
        private final ComboBox<IEnumParentSelection.Types> financialCombo;
        private final ComboBox<IEnumParentSelection.Types> guardianCombo;
        private final ComboBox<IEnumParentSelection.Types> emergencyCombo;
        private final TextField notesField;

        UnitCard(StudentParentLinkDto dto) {
            this.backing = dto;

            setPadding(false);
            setSpacing(true);
            setWidthFull();
            getStyle()
                    .set("padding", "14px")
                    .set("border-radius", "12px")
                    .set("background", "var(--lumo-base-color)")
                    .set("border", "1px solid var(--lumo-contrast-10pct)")
                    .set("gap", "10px");

            /* Header */
            Span title = new Span(I18n.t("student.parents.unit"));
            title.getStyle().set("font-weight", "600").set("font-size", "14px");

            Button removeBtn = new Button(VaadinIcon.TRASH.create());
            removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
            removeBtn.setTooltipText(I18n.t("student.parents.remove"));
            removeBtn.addClickListener(e -> removeUnit(this));

            HorizontalLayout header = new HorizontalLayout(title, removeBtn);
            header.setWidthFull();
            header.setJustifyContentMode(JustifyContentMode.BETWEEN);
            header.setAlignItems(Alignment.CENTER);

            /* Hint */
            Span hint = new Span(I18n.t("student.parents.select.hint"));
            hint.getStyle().set("font-size", "12px")
                    .set("color", "var(--lumo-secondary-text-color)");

            /* Father slot */
            fatherCombo = new ComboBox<>(I18n.t("student.parents.father"));
            fatherCombo.setItems(availableParents);
            fatherCombo.setItemLabelGenerator(StudentParentsEditor::parentLabel);
            fatherCombo.setClearButtonVisible(true);
            fatherCombo.setPlaceholder(I18n.t("student.parents.select.existing"));
            fatherCombo.setWidthFull();
            fatherCombo.setValue(findByCode(dto.getFather()));
            allParentCombos.add(fatherCombo);

            Button addFatherBtn = new Button(VaadinIcon.PLUS.create());
            addFatherBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SUCCESS);
            addFatherBtn.setTooltipText(I18n.t("student.parents.create.new"));
            addFatherBtn.addClickListener(e -> openCreateParent(this, true));

            HorizontalLayout fatherRow = new HorizontalLayout(fatherCombo, addFatherBtn);
            fatherRow.setWidthFull();
            fatherRow.setAlignItems(Alignment.END);
            fatherRow.setSpacing(true);
            fatherRow.expand(fatherCombo);

            /* Mother slot */
            motherCombo = new ComboBox<>(I18n.t("student.parents.mother"));
            motherCombo.setItems(availableParents);
            motherCombo.setItemLabelGenerator(StudentParentsEditor::parentLabel);
            motherCombo.setClearButtonVisible(true);
            motherCombo.setPlaceholder(I18n.t("student.parents.select.existing"));
            motherCombo.setWidthFull();
            motherCombo.setValue(findByCode(dto.getMother()));
            allParentCombos.add(motherCombo);

            Button addMotherBtn = new Button(VaadinIcon.PLUS.create());
            addMotherBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SUCCESS);
            addMotherBtn.setTooltipText(I18n.t("student.parents.create.new"));
            addMotherBtn.addClickListener(e -> openCreateParent(this, false));

            HorizontalLayout motherRow = new HorizontalLayout(motherCombo, addMotherBtn);
            motherRow.setWidthFull();
            motherRow.setAlignItems(Alignment.END);
            motherRow.setSpacing(true);
            motherRow.expand(motherCombo);

            /* Situation + responsibility selections */
            situationCombo = new ComboBox<>(I18n.t("student.parents.situation"));
            situationCombo.setItems(IEnumParentSituation.Types.values());
            situationCombo.setItemLabelGenerator(s -> I18n.t("parent.situation." + s.name()));
            situationCombo.setValue(dto.getSituation());

            primaryCombo = selectionCombo(I18n.t("student.parents.primary.contact"));
            primaryCombo.setValue(dto.getPrimaryContact());

            financialCombo = selectionCombo(I18n.t("student.parents.financial.responsible"));
            financialCombo.setValue(dto.getFinancialResponsible());

            guardianCombo = selectionCombo(I18n.t("student.parents.legal.guardian"));
            guardianCombo.setValue(dto.getLegalGuardian());

            emergencyCombo = selectionCombo(I18n.t("student.parents.emergency.contact"));
            emergencyCombo.setValue(dto.getEmergencyContact());

            notesField = new TextField(I18n.t("student.parents.notes"));
            notesField.setValue(dto.getNotes() == null ? "" : dto.getNotes());
            notesField.setWidthFull();

            FormLayout form = new FormLayout();
            form.setResponsiveSteps(
                    new FormLayout.ResponsiveStep("0", 1),
                    new FormLayout.ResponsiveStep("600px", 2));
            form.setWidthFull();
            form.add(situationCombo, primaryCombo);
            form.add(financialCombo, guardianCombo);
            form.add(emergencyCombo, 2);
            form.add(notesField, 2);

            add(header, hint, fatherRow, motherRow, form);
        }

        void selectFather(ParentMinDto parent) {
            fatherCombo.setValue(parent);
        }

        void selectMother(ParentMinDto parent) {
            motherCombo.setValue(parent);
        }

        StudentParentLinkDto toDto() {
            StudentParentLinkDto out = new StudentParentLinkDto();
            out.setId(backing.getId());
            out.setFather(fatherCombo.getValue() == null ? null : fatherCombo.getValue().getCode());
            out.setMother(motherCombo.getValue() == null ? null : motherCombo.getValue().getCode());
            out.setSituation(situationCombo.getValue());
            out.setPrimaryContact(primaryCombo.getValue());
            out.setFinancialResponsible(financialCombo.getValue());
            out.setLegalGuardian(guardianCombo.getValue());
            out.setEmergencyContact(emergencyCombo.getValue());
            out.setNotes(blankToNull(notesField.getValue()));

            // preserve read-only nested refs from the original DTO
            out.setFatherRef(backing.getFatherRef());
            out.setMotherRef(backing.getMotherRef());
            return out;
        }
    }
}