package eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolsection.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.enums.IEnumSectionStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.SchoolSectionsPanel;
import lombok.extern.slf4j.Slf4j;

/**
 * Shared form of the school section create/update dialogs. {@code id} is never
 * shown; {@code code} is read-only (server-assigned). Sections have no
 * attachments and no date range — only {@code name}, {@code description} and
 * the lifecycle {@code status}.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractSchoolSectionFormDialog extends PilotActionDialog {

    final SchoolSectionsPanel parentView;
    final SchoolSectionServiceApi service;
    private final String messagePrefix;
    private final boolean creating;

    TextField nameField;
    TextField codeField;
    TextArea descriptionArea;
    Checkbox activeCheckbox;

    AbstractSchoolSectionFormDialog(String title,
                                    Runnable onSuccess,
                                    String messagePrefix,
                                    boolean creating,
                                    SchoolSectionsPanel parentView,
                                    SchoolSectionServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    /**
     * The DTO that receives the form values on save.
     */
    abstract SchoolSectionDto target();

    /**
     * Persists the DTO; returns the stored section id, or null after appending an error.
     */
    abstract Long persist(SchoolSectionDto dto);

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildIdentificationSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("school.section.dialog.details.section.identification"), VaadinIcon.TAG);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("school.section.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("school.section.field.name.placeholder"));

        codeField = new TextField(I18n.t("school.section.field.code"));
        codeField.setReadOnly(true);

        descriptionArea = PilotDialogLayout.tall(new TextArea(I18n.t("school.section.field.description")));
        descriptionArea.setPlaceholder(I18n.t("school.section.field.description.placeholder"));

        activeCheckbox = new Checkbox(I18n.t("school.section.field.active"));

        form.add(nameField, codeField, descriptionArea, activeCheckbox);
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(SchoolSectionDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        descriptionArea.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        activeCheckbox.setValue(IEnumSectionStatus.Types.ACTIVE.equals(dto.getStatus()));
    }

    private void applyTo(SchoolSectionDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDescription(descriptionArea.getValue());
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumSectionStatus.Types.ACTIVE
                : IEnumSectionStatus.Types.INACTIVE);
    }

    private boolean isValid() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("school.section.error.name.required"));
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            SchoolSectionDto dto = target();
            applyTo(dto);

            Long sectionId = persist(dto);
            if (sectionId == null) {
                return false;
            }

            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            log.error("Error saving school section", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}