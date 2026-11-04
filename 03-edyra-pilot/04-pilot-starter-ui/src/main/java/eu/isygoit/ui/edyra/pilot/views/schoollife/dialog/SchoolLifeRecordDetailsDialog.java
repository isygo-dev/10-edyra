package eu.isygoit.ui.edyra.pilot.views.schoollife.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.List;

public final class SchoolLifeRecordDetailsDialog extends PilotDetailsDialog {

    public SchoolLifeRecordDetailsDialog(String titleKey, Object titleArgument, List<Detail> fields) {
        super(I18n.t(titleKey, titleArgument));
        applyWidth(PilotDialogLayout.WIDTH_M);
        Div details = createDetailGrid();
        for (Detail field : fields) {
            addFieldToGrid(details, field.icon, I18n.t(field.labelKey),
                    field.value == null ? "—" : field.value.toString());
        }
        addTab(I18n.t("pilot.dialog.tab.general"),
                createSection(I18n.t("pilot.dialog.tab.general"), details));
    }

    public static final class Detail {
        private final VaadinIcon icon;
        private final String labelKey;
        private final Object value;

        public Detail(VaadinIcon icon, String labelKey, Object value) {
            this.icon = icon;
            this.labelKey = labelKey;
            this.value = value;
        }
    }
}
