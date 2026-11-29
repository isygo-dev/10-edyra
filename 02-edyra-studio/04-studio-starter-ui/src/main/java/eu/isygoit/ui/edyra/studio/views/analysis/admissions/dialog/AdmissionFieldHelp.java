package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioFieldHelp;

/**
 * The "?" help of the fields of the admission dialogs: the explanation of a field is the bundle text
 * {@code admission.prospect.help.<field>} (prospect and its workflow dialogs) or
 * {@code admission.group.help.<field>} (group and its dialogs).
 */
final class AdmissionFieldHelp {

    private AdmissionFieldHelp() {
    }

    /**
     * @param field the field to explain
     * @param key   the full bundle key of its explanation
     */
    static Div of(Component field, String key) {
        return StudioFieldHelp.of(field, I18n.t(key));
    }
}
