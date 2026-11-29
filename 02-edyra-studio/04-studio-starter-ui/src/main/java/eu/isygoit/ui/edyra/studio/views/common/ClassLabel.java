package eu.isygoit.ui.edyra.studio.views.common;

/**
 * How a class is written wherever a student's class is shown: the school level name first, then the class name and its
 * code, e.g. {@code 6th grade - 6A (CLS000012)}. Missing parts are left out. Stateless.
 */
public final class ClassLabel {

    private ClassLabel() {
    }

    /**
     * @param levelName school level name, may be {@code null}
     * @param className class name, may be {@code null}
     * @param classCode class code, may be {@code null}
     */
    public static String of(String levelName, String className, String classCode) {
        StringBuilder label = new StringBuilder();
        if (levelName != null && !levelName.isBlank()) {
            label.append(levelName.trim());
        }
        if (className != null && !className.isBlank()) {
            if (!label.isEmpty()) {
                label.append(" - ");
            }
            label.append(className.trim());
        }
        if (classCode != null && !classCode.isBlank()) {
            if (!label.isEmpty()) {
                label.append(' ');
            }
            label.append('(').append(classCode.trim()).append(')');
        }
        return label.toString();
    }
}
