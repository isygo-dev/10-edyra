package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.enums.IEnumCurrency;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Every amount of the studio is shown in the currency set in the institution profile: {@code 1 234,56 €},
 * {@code $1,234.56}, {@code 1 234,567 د. ت.}. The currency is read once per user session (from the first institution
 * profile) and replaced as soon as the profile is saved ({@link #use(IEnumCurrency.Types)}); until it is known, or if
 * it cannot be read, the default currency is used. UI thread only.
 */
@Slf4j
@Component
public class StudioMoney {

    private static final Class<IEnumCurrency.Types> SESSION_KEY = IEnumCurrency.Types.class;
    private static volatile StudioMoney instance;

    private final ObjectProvider<InstitutionProfileServiceApi> profileService;

    /**
     * The profile service is optional: without it (e.g. a mock setup) the default currency applies.
     */
    public StudioMoney(ObjectProvider<InstitutionProfileServiceApi> profileService) {
        this.profileService = profileService;
        instance = this;
    }

    /**
     * The currency of the institution (the default one while unknown).
     */
    public static IEnumCurrency.Types currency() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            IEnumCurrency.Types known = session.getAttribute(SESSION_KEY);
            if (known != null) {
                return known;
            }
        }
        StudioMoney loader = instance;
        IEnumCurrency.Types loaded = loader == null ? null : loader.load();
        if (loaded != null && session != null) {
            session.setAttribute(SESSION_KEY, loaded);
        }
        return loaded == null ? IEnumCurrency.DEFAULT : loaded;
    }

    /**
     * Remembers the currency just saved in the institution profile.
     */
    public static void use(IEnumCurrency.Types currency) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(SESSION_KEY, currency == null ? IEnumCurrency.DEFAULT : currency);
        }
    }

    /**
     * The amount with the currency symbol, {@code "-"} when there is no amount.
     */
    public static String format(Number amount) {
        if (amount == null) {
            return "-";
        }
        IEnumCurrency.Types currency = currency();
        UI ui = UI.getCurrent();
        Locale locale = ui != null && ui.getLocale() != null ? ui.getLocale() : Locale.getDefault();
        NumberFormat number = NumberFormat.getNumberInstance(eu.isygoit.ui.common.component.NumberStyle.localize(locale));
        number.setMinimumFractionDigits(currency.fractionDigits());
        number.setMaximumFractionDigits(currency.fractionDigits());
        String text = number.format(toDecimal(amount).setScale(currency.fractionDigits(), RoundingMode.HALF_UP));
        return currency.symbolFirst() ? currency.symbol() + text : text + " " + currency.symbol();
    }

    private static BigDecimal toDecimal(Number amount) {
        return amount instanceof BigDecimal decimal ? decimal : new BigDecimal(amount.toString());
    }

    private IEnumCurrency.Types load() {
        try {
            InstitutionProfileServiceApi service = profileService.getIfAvailable();
            if (service == null) {
                return null;
            }
            var response = service.findAllList();
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // a profile without a currency (not chosen yet) means the default one, and is remembered as such
                return response.getBody().stream().findFirst()
                        .map(InstitutionProfileDto::getCurrency).orElse(IEnumCurrency.DEFAULT);
            }
        } catch (Exception failure) {
            log.warn("Could not read the institution currency, using the default one", failure);
        }
        return null;
    }
}
