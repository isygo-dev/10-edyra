package eu.isygoit.ui.edyra.pilot.views.common;

import eu.isygoit.ui.common.dialog.DialogUploads;

/**
 * Pilot entry point to the shared upload limits (see {@link DialogUploads}).
 */
public final class PilotUploads {

    public static final int MAX_FILE_BYTES = DialogUploads.MAX_FILE_BYTES;
    public static final String[] DOCUMENT_MIME_TYPES = DialogUploads.DOCUMENT_MIME_TYPES;

    private PilotUploads() {
    }
}
