package eu.isygoit.service.impl;

import eu.isygoit.dto.data.MailMessageDto;
import eu.isygoit.enums.IEnumEmailTemplate;
import eu.isygoit.remote.mms.MmsMailMessageFeignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimetablePublicationNotifier {

    private static final String ATTACHMENT_CONTENT_TYPE = "application/pdf";

    private final MmsMailMessageFeignService mailMessageService;
    private final TimetablePublicationDataService publicationDataService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTimetablePublished(TimetablePublishedEvent event) {
        try {
            sendPublication(event);
        } catch (Exception exception) {
            log.error("Failed to notify timetable recipients for {}", event.timetableCode(), exception);
        }
    }

    private void sendPublication(TimetablePublishedEvent event) throws Exception {
        if (!StringUtils.hasText(event.tenant())) {
            log.error("Skipping timetable publication notification for {}; sender tenant is missing",
                    event.timetableCode());
            return;
        }

        TimetablePublicationData publication = publicationDataService
                .prepare(event.tenant(), event.timetableCode())
                .orElse(null);
        if (publication == null) {
            log.warn("Skipping timetable publication notification; timetable {} or its class is missing",
                    event.timetableCode());
            return;
        }
        if (publication.recipients().isEmpty()) {
            log.warn("No email recipients found for published timetable {}", event.timetableCode());
            return;
        }

        String attachmentName = "timetable-" + safeFilePart(publication.timetableCode()) + ".pdf";
        for (TimetablePublicationData.Recipient recipient : publication.recipients()) {
            try {
                ResponseEntity<?> response = mailMessageService.sendMail(
                        event.tenant(),
                        IEnumEmailTemplate.Types.NEW_POST_PUBLISHED_TEMPLATE,
                        createMessage(event.tenant(), publication, recipient, attachmentName));
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    log.error("MMS rejected timetable publication notification for recipient type {} (HTTP {})",
                            recipient.type(), response == null ? "no response" : response.getStatusCode().value());
                }
            } catch (Exception exception) {
                log.error("MMS failed to send timetable publication notification for recipient type {}",
                        recipient.type(), exception);
            }
        }
    }

    private MailMessageDto createMessage(String tenant,
                                         TimetablePublicationData publication,
                                         TimetablePublicationData.Recipient recipient,
                                         String attachmentName) throws IOException {
        Map<String, String> variables = Map.of(
                "V_FULLNAME", recipient.name(),
                "V_CLASS_NAME", publication.className(),
                "V_TIMETABLE_NAME", publication.timetableName(),
                "V_START_DATE", publication.startDate(),
                "V_END_DATE", publication.endDate()
        );
        List<MultipartFile> attachments = List.of(new PdfMultipartFile(attachmentName, publication.pdf()));
        return MailMessageDto.builder()
                .senderTenant(tenant)
                .templateName(IEnumEmailTemplate.Types.NEW_POST_PUBLISHED_TEMPLATE)
                .fromAddr("noreply@lafontaine.com")
                .toAddr(recipient.email())
                .subject("Published timetable: " + publication.timetableName())
                .variables(MailMessageDto.getVariablesAsString(variables))
                .resources(attachments)
                .build();
    }

    private String safeFilePart(String value) {
        return value == null ? "schedule" : value.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private static final class PdfMultipartFile implements MultipartFile {

        private final String fileName;
        private final byte[] content;

        private PdfMultipartFile(String fileName, byte[] content) {
            this.fileName = fileName;
            this.content = content.clone();
        }

        @Override
        public String getName() {
            return "resources";
        }

        @Override
        public String getOriginalFilename() {
            return fileName;
        }

        @Override
        public String getContentType() {
            return ATTACHMENT_CONTENT_TYPE;
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content.clone();
        }

        @Override
        public java.io.InputStream getInputStream() {
            return new java.io.ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File destination) throws IOException {
            java.nio.file.Path parent = destination.toPath().getParent();
            if (parent != null) {
                java.nio.file.Files.createDirectories(parent);
            }
            java.nio.file.Files.write(destination.toPath(), content);
        }
    }
}
