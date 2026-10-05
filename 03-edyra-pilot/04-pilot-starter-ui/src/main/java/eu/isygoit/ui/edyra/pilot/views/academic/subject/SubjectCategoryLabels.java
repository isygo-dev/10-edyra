package eu.isygoit.ui.edyra.pilot.views.academic.subject;

import eu.isygoit.enums.IEnumSubjectCategory;
import eu.isygoit.i18n.I18n;

public final class SubjectCategoryLabels {

    private SubjectCategoryLabels() {
    }

    public static String label(IEnumSubjectCategory.Types category) {
        if (category == null) {
            return "-";
        }
        String key = "enum." + category.name();
        return I18n.hasKey(key) ? I18n.enumLabel(category) : category.meaning();
    }
}
