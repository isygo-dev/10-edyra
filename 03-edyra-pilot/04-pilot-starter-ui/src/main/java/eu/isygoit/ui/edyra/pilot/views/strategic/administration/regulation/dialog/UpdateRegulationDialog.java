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
 * Update dialog for a regulation.
 * <p>
 * Identity fields ({@code category}, {@code key}, {@code scopeType}) are
 * immutable and rendered read-only. The rest of the payload is editable,
 * with a dynamic VALUE / SCRIPT switch and a runtime-resizable script editor.
 */
public class UpdateRegulationDialog extends AbstractRegulationFormDialog {

    private final RegulationDto original;

    public UpdateRegulationDialog(RegulationsPanel parentView,
                                  RegulationServiceApi service,
                                  RegulationDto original,
                                  Runnable onSuccess) {
        super(I18n.t("regulation.dialog.update.title", original.getKey()),
                parentView, service, onSuccess,
                true); // identity read-only
        this.original = original;
        setOkButtonText(I18n.t("regulation.dialog.update.button"));
        prefill();
    }

    // ==================================================================
    // Prefill — null-safe for all TextField / TextArea
    // ==================================================================

    private void prefill() {
        // ─── Identity ──────────────────────────────────────────────
        categoryCombo.setValue(original.getCategory());
        keyField.setValue(nz(original.getKey()));
        codeField.setValue(nz(original.getCode()));
        scopeTypeCombo.setValue(original.getScopeType());

        // Scope ref : null when TENANT → ""
        scopeRefField.setValue(nz(original.getScopeRef()));
        scopeRefField.setEnabled(original.getScopeType() != IEnumRegulationScopeType.Types.TENANT);

        // ─── Mode ──────────────────────────────────────────────────
        modeCombo.setValue(original.getMode() != null
                ? original.getMode()
                : IEnumRegulationMode.Types.VALUE);

        // ─── VALUE payload ─────────────────────────────────────────
        valueTypeCombo.setValue(original.getValueType());
        valueField.setValue(nz(original.getValue()));

        // ─── SCRIPT payload ────────────────────────────────────────
        scriptLanguageCombo.setValue(original.getScriptLanguage());
        scriptField.setValue(nz(original.getScript()));
        inputTypeField.setValue(nz(original.getInputType()));
        outputTypeField.setValue(nz(original.getOutputType()));

        // ─── Versioning ────────────────────────────────────────────
        effectiveFromPicker.setValue(original.getEffectiveFrom());
        effectiveToPicker.setValue(original.getEffectiveTo());

        // ─── Metadata ──────────────────────────────────────────────
        descriptionField.setValue(nz(original.getDescription()));
        activeCheckbox.setValue(original.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);

        // Apply visibility based on loaded mode
        toggleMode(modeCombo.getValue());
    }

    // ==================================================================
    // Save
    // ==================================================================

    @Override
    protected boolean onOk() {
        if (modeCombo.getValue() == null) {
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

        parentView.showLoading(true);
        try {
            // ─── Payload ───────────────────────────────────────────
            original.setMode(modeCombo.getValue());
            original.setValueType(script ? null : valueTypeCombo.getValue());
            original.setValue(script ? null : trim(valueField.getValue()));
            original.setScriptLanguage(script ? scriptLanguageCombo.getValue() : null);
            original.setScript(script ? scriptField.getValue() : null);
            original.setInputType(script ? trim(inputTypeField.getValue()) : null);
            original.setOutputType(script ? trim(outputTypeField.getValue()) : null);

            // ─── Scope ref : must be null when TENANT ──────────────
            if (original.getScopeType() == IEnumRegulationScopeType.Types.TENANT) {
                original.setScopeRef(null);
            } else {
                original.setScopeRef(trim(scopeRefField.getValue()));
            }

            // ─── Versioning & metadata ─────────────────────────────
            original.setEffectiveFrom(effectiveFromPicker.getValue());
            original.setEffectiveTo(effectiveToPicker.getValue());
            original.setDescription(trim(descriptionField.getValue()));
            original.setStatus(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED);

            ResponseEntity<RegulationDto> response =
                    service.update(original.getId(), original);

            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("regulation.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("regulation.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("regulation.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}