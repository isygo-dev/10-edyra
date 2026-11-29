package eu.isygoit.ui.edyra.studio.views.common;

import java.util.ArrayList;
import java.util.List;

/**
 * Java-side colors for components that cannot consume the shared CSS tokens,
 * such as canvas-rendered charts and calendar event palettes.
 */
public final class StudioUiPalette {

    public static final String PRIMARY = "#0c66e4";
    public static final String SUCCESS = "#1f845a";
    public static final String WARNING = "#a54800";
    public static final String DANGER = "#c9372c";
    public static final String INFO = "#0055cc";
    public static final String TEXT = "#172b4d";
    public static final String TEXT_MUTED = "#44546f";
    public static final String SURFACE = "#ffffff";
    public static final String BORDER_LIGHT = "#e0e3e9";
    public static final String BORDER_MEDIUM = "#d3d6dc";
    public static final String CONTRAST = "#a4aab4";

    private static final String[][] CALENDAR_EVENT_PALETTE = {
            {"#E9F2FF", PRIMARY},
            {"#F3E5F5", "#8E24AA"},
            {"#E8F5E9", "#2E7D32"},
            {"#FFF3E0", "#EF6C00"},
            {"#FCE4EC", "#C2185B"},
            {"#E0F7FA", "#00838F"},
            {"#FFF8E1", "#F9A825"},
            {"#EDE7F6", "#5E35B1"}
    };

    private StudioUiPalette() {
    }

    public static List<String[]> calendarEventPalette() {
        List<String[]> colors = new ArrayList<>(CALENDAR_EVENT_PALETTE.length);
        for (String[] colorPair : CALENDAR_EVENT_PALETTE) {
            colors.add(colorPair.clone());
        }
        return List.copyOf(colors);
    }
}
