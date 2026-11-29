package eu.isygoit.ui.edyra.studio.i18n;

import com.vaadin.flow.server.VaadinSession;
import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.enums.IEnumNumeralSystem;
import eu.isygoit.i18n.DefaultLanguageProvider;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.NumberStyle;
import eu.isygoit.ui.common.layout.UserLanguage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

/**
 * What the institution profile sets for every user's display: the default language and the digits (Latin or
 * Arabic-Indic) numbers and dates are written with. The core applies them when a user's UI starts; a language the
 * user picked himself always wins over the institution's default. The profile is read once per session, only for a
 * signed-in user, and kept in the session until it is saved again.
 */
@Slf4j
@Component
public class InstitutionDefaults implements DefaultLanguageProvider {

    private static final String SESSION_KEY = "wams-institution-display";

    private final ObjectProvider<InstitutionProfileServiceApi> profileService;

    public InstitutionDefaults(ObjectProvider<InstitutionProfileServiceApi> profileService) {
        this.profileService = profileService;
    }

    /**
     * Call after the profile is saved: the new digits apply to this session at once, and so does the new default
     * language for a user who has not picked a language of his own.
     */
    public static void saved(InstitutionProfileDto profile) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(SESSION_KEY, profile);
        }
        NumberStyle.use((profile.getNumeralSystem() == null
                ? IEnumNumeralSystem.DEFAULT : profile.getNumeralSystem()).unicodeKey());
        if (UserLanguage.chosen().isEmpty() && profile.getDefaultLanguage() != null) {
            UserLanguage.supported(Locale.forLanguageTag(profile.getDefaultLanguage()))
                    .ifPresent(I18n::setLocale);
        }
    }

    @Override
    public Optional<Locale> defaultLanguage() {
        return profile().map(InstitutionProfileDto::getDefaultLanguage)
                .filter(language -> !language.isBlank())
                .map(Locale::forLanguageTag);
    }

    @Override
    public Optional<String> numeralSystem() {
        return profile().map(profile -> profile.getNumeralSystem() == null
                ? IEnumNumeralSystem.DEFAULT.unicodeKey() : profile.getNumeralSystem().unicodeKey());
    }

    private Optional<InstitutionProfileDto> profile() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null && session.getAttribute(SESSION_KEY) instanceof InstitutionProfileDto cached) {
            return Optional.of(cached);
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        InstitutionProfileServiceApi service = profileService.getIfAvailable();
        if (service == null) {
            return Optional.empty();
        }
        try {
            var response = service.findAllList();
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Optional<InstitutionProfileDto> found = response.getBody().stream().findFirst();
                if (session != null) {
                    found.ifPresent(profile -> session.setAttribute(SESSION_KEY, profile));
                }
                return found;
            }
        } catch (Exception failure) {
            log.debug("Could not read the institution display settings", failure);
        }
        return Optional.empty();
    }
}
