package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.RegulationsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Create dialog for a regulation. Identity is editable.
 */
public class CreateRegulationDialog extends AbstractRegulationFormDialog {

    public CreateRegulationDialog(RegulationsPanel parentView,
                                  RegulationServiceApi service,
                                  Runnable onSuccess) {
        super(I18n.t("regulation.dialog.create.title"),
                parentView, service, onSuccess,
                false); // identity editable
        setOkButtonText(I18n.t("regulation.dialog.create.button"));
    }

    @Override
    protected boolean onOk() {
        // ─── Validation ────────────────────────────────────────────
        if (categoryCombo.getValue() == null
                || isBlank(keyField.getValue())
                || modeCombo.getValue() == null
                || scopeTypeCombo.getValue() == null) {
            append(I18n.t("regulation.error.fields.required"));
            return false;
        }

        boolean script = modeCombo.getValue() == IEnumRegulationMode.Types.SCRIPT;

        if (!script && isBlank(valueField.getValue())) {
            append(I18n.t("regulation.error.value.required"));
            return false;
        }
        if (script && (isBlank(scriptField.getValue())
                || isBlank(inputTypeField.getValue())
                || isBlank(outputTypeField.getValue()))) {
            append(I18n.t("regulation.error.script.required"));
            return false;
        }

        // ─── Build & persist ───────────────────────────────────────
        parentView.showLoading(true);
        try {
            RegulationDto dto = RegulationDto.builder()
                    .category(categoryCombo.getValue())
                    .key(keyField.getValue().trim())
                    .mode(modeCombo.getValue())
                    .valueType(script ? null : valueTypeCombo.getValue())
                    .value(script ? null : trim(valueField.getValue()))
                    .scriptLanguage(script ? scriptLanguageCombo.getValue() : null)
                    .script(script ? scriptField.getValue() : null)
                    .inputType(script ? trim(inputTypeField.getValue()) : null)
                    .outputType(script ? trim(outputTypeField.getValue()) : null)
                    .scopeType(scopeTypeCombo.getValue())
                    .scopeRef(scopeTypeCombo.getValue() == IEnumRegulationScopeType.Types.TENANT
                            ? null
                            : trim(scopeRefField.getValue()))
                    .effectiveFrom(effectiveFromPicker.getValue())
                    .effectiveTo(effectiveToPicker.getValue())
                    .description(trim(descriptionField.getValue()))
                    .status(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .build();

            ResponseEntity<RegulationDto> response = service.create(dto);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("regulation.dialog.create.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("regulation.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("regulation.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}