package eu.isygoit.ui.edyra.studio.views.communication.messages.dialog;

import eu.isygoit.api.MessageFacadeServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.communication.messages.MessageView;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;

/**
 * Update dialog for {@link MessageDto}. The form itself lives in
 * {@link AbstractMessageFormDialog}; this class only updates the message
 * and wires the attachment manager to the backend (download / delete).
 */
@Slf4j
public class UpdateMessageDialog extends AbstractMessageFormDialog {

    private final MessageDto original;

    public UpdateMessageDialog(MessageView parentView,
                               MessageFacadeServiceApi service,
                               RecipientGroupServiceApi recipientGroupService,
                               StaffFacadeServiceApi staffService,
                               MessageDto original,
                               Runnable onSuccess) {
        super(I18n.t("message.dialog.update.title", original.getTitle()), onSuccess,
                "message.dialog.update", parentView, service, recipientGroupService, staffService);
        this.original = original;
        setOkButtonText(I18n.t("message.dialog.update.button"));

        buildForm();
        fillFrom(original);
        loadExistingFiles();
    }

    @Override
    MessageDto target() {
        return original;
    }

    @Override
    Long persist(MessageDto dto) {
        var response = service.update(dto.getId(), dto);
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            String reason = response == null
                    ? "no response"
                    : "HTTP " + response.getStatusCode().value();
            append(I18n.t("message.dialog.update.error", reason));
            return null;
        }
        return dto.getId();
    }

    /**
     * Wires the multi-file manager: download through the backend, delete via
     * the dedicated endpoint, and keep {@link MessageDto#setAdditionalFiles}
     * in sync so the next save does not re-upload the same attachments.
     */
    @Override
    AdditionalFilesManager<MessageLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<MessageLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    var response = service.deleteAdditionalFile(original.getId(), fileId);
                    return response != null
                            && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    /**
     * Attachments are not always part of the list payload: reload them when
     * missing before feeding the manager.
     */
    private void loadExistingFiles() {
        MessageDto source = original;
        boolean needsReload = original.getId() != null
                && (original.getAdditionalFiles() == null || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response != null
                        && response.getStatusCode().is2xxSuccessful()
                        && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full message {}", original.getId(), ex);
            }
        }

        additionalFilesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }
}