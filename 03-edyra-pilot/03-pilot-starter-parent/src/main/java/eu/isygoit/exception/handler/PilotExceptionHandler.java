package eu.isygoit.exception.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import eu.isygoit.api.AppParameterServiceApi;
import eu.isygoit.config.AppProperties;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.data.MailMessageDto;
import eu.isygoit.enums.IEnumEmailTemplate;
import eu.isygoit.exception.CodedManagedException;
import eu.isygoit.service.IMsgService;
import eu.isygoit.types.EmailSubjects;
import eu.isygoit.types.MsgTemplateVariables;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The type Kms exception handler.
 */
@Slf4j
@Component
public class PilotExceptionHandler extends ControllerExceptionHandler {

    private static final int MAX_LISTED = 25;

    private final AppProperties appProperties;

    @Autowired
    private IMsgService msgService;
    @Autowired
    private AppParameterServiceApi appParameterService;


    /**
     * Instantiates a new Kms exception handler.
     *
     * @param appProperties the app properties
     */
    public PilotExceptionHandler(AppProperties appProperties) {
        this.appProperties = appProperties;
        // Coded refusals (timetable Plan, status workflow, ...): the bundle text of the exception code, with its
        // {n} placeholders filled.
        registerHandler(CodedManagedException.class, ex -> render((CodedManagedException) ex));
    }

    /**
     * The translated text of a coded refusal. A refusal that groups others lists their first lines as facts and
     * merges their corrections (without repeats), in the structure the screen displays.
     */
    private String render(CodedManagedException coded) {
        String own = renderOne(coded);
        if (coded.getCauses().isEmpty()) {
            return own;
        }
        Locale locale = LocaleContextHolder.getLocale();
        List<String> facts = new ArrayList<>();
        Set<String> fixes = new LinkedHashSet<>();
        for (CodedManagedException cause : coded.getCauses()) {
            boolean inFix = false;
            boolean summaryTaken = false;
            for (String raw : render(cause).split("\\R")) {
                String line = raw.strip();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.startsWith("#")) {
                    inFix = line.startsWith("#>");
                    summaryTaken = true;
                } else if (inFix) {
                    fixes.add(line.startsWith("- ") ? line.substring(2).strip() : line);
                } else if (!summaryTaken) {
                    facts.add(line);
                    summaryTaken = true;
                }
            }
        }
        StringBuilder text = new StringBuilder(own).append("\n# ")
                .append(getLocaleService().getMessage(coded.getMsgLocale() + ".facts", locale));
        facts.stream().limit(MAX_LISTED).forEach(fact -> text.append("\n- ").append(fact));
        if (facts.size() > MAX_LISTED) {
            text.append("\n- ").append(MessageFormat.format(
                    getLocaleService().getMessage(coded.getMsgLocale() + ".more", locale), facts.size() - MAX_LISTED));
        }
        if (!fixes.isEmpty()) {
            text.append("\n#> ").append(getLocaleService().getMessage(coded.getMsgLocale() + ".fixes", locale));
            fixes.forEach(fix -> text.append("\n- ").append(fix));
        }
        return text.toString();
    }

    private String renderOne(CodedManagedException coded) {
        String text = getLocaleService().getMessage(coded.getMsgLocale(), LocaleContextHolder.getLocale());
        // An argument written "i18n:<key>" is a value (an enum constant, ...) to translate, not to print.
        Object[] args = coded.getArgs().stream()
                .map(arg -> arg.startsWith(CodedManagedException.TRANSLATED_ARG_PREFIX)
                        ? getLocaleService().getMessage(
                        arg.substring(CodedManagedException.TRANSLATED_ARG_PREFIX.length()),
                        LocaleContextHolder.getLocale())
                        : arg)
                .toArray();
        return args.length == 0 ? text : MessageFormat.format(text, args);
    }

    @Override
    public void processUnmanagedException(String message) {
        //Email message error to system admin
        log.error(message);
        try {
            ResponseEntity<String> result = appParameterService.getTechnicalAdminEmail();
            if (result.getStatusCode().is2xxSuccessful() && result.hasBody() && StringUtils.hasText(result.getBody())) {
                String techAdminEmail = result.getBody();
                try {
                    MailMessageDto mailMessageDto = MailMessageDto.builder()
                            .subject(EmailSubjects.UNMANAGED_EXCEPTION)
                            .senderTenant(TenantConstants.SUPER_TENANT_NAME)
                            .toAddr(techAdminEmail)
                            .fromAddr("noreply@" + TenantConstants.DEFAULT_TENANT_NAME.toLowerCase() + ".com")
                            .templateName(IEnumEmailTemplate.Types.UNMANAGED_EXCEPTION_TEMPLATE)
                            .variables(MailMessageDto.getVariablesAsString(Map.of(
                                    //Common vars
                                    MsgTemplateVariables.V_EXCEPTION, message
                            )))
                            .build();
                    //Send the email message
                    msgService.sendMessage(TenantConstants.SUPER_TENANT_NAME, mailMessageDto, appProperties.isSendAsyncEmail());
                } catch (JsonProcessingException e) {
                    log.error("<Error>: send unmanaged exception email : {} ", e);
                }
            } else {
                log.error("<Error>: technical email not found");
            }
        } catch (Exception e) {
            log.error("Remote feign call failed : ", e);
            //throw new RemoteCallFailedException(e);
        }
    }
}
