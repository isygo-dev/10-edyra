package eu.isygoit.ui.edyra.studio.views.schoollife.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.util.List;

public final class SchoolLifeRecordDetailsDialog extends StudioDetailsDialog {

    public SchoolLifeRecordDetailsDialog(String titleKey, Object titleArgument, List<Detail> fields) {
        super(I18n.t(titleKey, titleArgument));
        applyWidth(StudioDialogLayout.WIDTH_M);
        Div details = createDetailGrid();
        for (Detail field : fields) {
            addFieldToGrid(details, field.icon, I18n.t(field.labelKey),
                    field.value == null ? "—" : field.value.toString());
        }
        addTab(I18n.t("studio.dialog.tab.general"),
                createSection(I18n.t("studio.dialog.tab.general"), details));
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
