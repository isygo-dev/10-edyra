package eu.isygoit.ui.edyra.studio.views.academic.parent.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StudentImageServiceApi;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.dialog.DialogLayout;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.List;

/**
 * Read-only list of a parent's children (the students whose family units name the parent as father or mother),
 * as cards with a large, square, rounded photo, the name, the code, the status and gender tags and the contact
 * and registration details.
 *
 * <p>The cards reuse the look of the student parents dialog ({@code student-parents-grid} /
 * {@code student-parent-card}). Photos are fetched when the dialog is built, like the other details dialogs, and
 * each can be replaced with the camera button over its corner (crop, upload, refresh in place).
 */
@Slf4j
public class ParentChildrenDialog extends DetailsViewDialog {

    private final StudentImageServiceApi imageService;

    /**
     * @param parent       the parent whose children are listed
     * @param children     the children (may be empty)
     * @param loadFailed   true when the children could not be loaded, so an error is shown instead of "none"
     * @param imageService downloads the children's photos
     */
    public ParentChildrenDialog(ParentMinDto parent,
                                List<StudentMinDto> children,
                                boolean loadFailed,
                                StudentImageServiceApi imageService) {
        super(I18n.t("parent.children.dialog.title", parentName(parent)));
        this.imageService = imageService;

        DialogLayout.size(this, children != null && children.size() > 2
                ? DialogLayout.WIDTH_L : DialogLayout.WIDTH_M);

        if (loadFailed) {
            add(message("parent.children.load.error"));
        } else if (children == null || children.isEmpty()) {
            add(message("parent.children.dialog.empty"));
        } else {
            Div grid = new Div();
            grid.addClassName("student-parents-grid");
            children.forEach(child -> grid.add(buildCard(child)));
            add(grid);
        }
    }

    private static String parentName(ParentMinDto parent) {
        String first = parent.getFirstName() == null ? "" : parent.getFirstName();
        String last = parent.getLastName() == null ? "" : parent.getLastName();
        String name = (first + " " + last).trim();
        return name.isEmpty() && parent.getCode() != null ? parent.getCode() : name;
    }

    private static String childName(StudentMinDto child) {
        String name = ((child.getFirstName() == null ? "" : child.getFirstName()) + " "
                + (child.getLastName() == null ? "" : child.getLastName())).trim();
        if (StringUtils.hasText(child.getTitle()) && !name.isEmpty()) {
            name = child.getTitle().trim() + " " + name;
        }
        if (!name.isEmpty()) {
            return name;
        }
        return StringUtils.hasText(child.getCode()) ? child.getCode() : "-";
    }

    private Component message(String key) {
        Span text = new Span(I18n.t(key));
        text.addClassName("student-parent-card__empty");
        return text;
    }

    private Component buildCard(StudentMinDto child) {
        Div card = new Div();
        card.addClassNames("student-parent-card", "student-parent-card--child");

        String name = childName(child);
        Span nameSpan = new Span(name);
        nameSpan.addClassName("student-parent-card__name");

        Div chips = new Div();
        chips.addClassName("student-parent-card__chips");
        if (StringUtils.hasText(child.getCode())) {
            Span code = new Span(child.getCode());
            code.addClassName("status-chip");
            code.addClassName("status-chip--neutral");
            chips.add(code);
        }
        if (child.getStatus() != null) {
            chips.add(StudioEnumTag.of(child.getStatus(), "student.status"));
        }
        if (child.getGender() != null) {
            chips.add(StudioEnumTag.of(child.getGender(), "student.gender"));
        }

        Div grid = createDetailGrid();
        grid.addClassName("wams-card__detail-grid--single-column");
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("student.field.email"), child.getEmail(), false);
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("student.field.phone"), PhoneField.forDisplay(child.getPhone()), false);
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("student.field.admission.number"),
                child.getAdmissionNumber(), false);
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("student.field.registration.number"),
                child.getRegistrationNumber(), false);
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("student.field.enrollment.date"),
                BidiLtr.wrap(LocaleAwareDateFormat.format(child.getEnrollmentDate())), false);
        Div details = new Div(grid);
        details.addClassName("student-parent-card__details");

        card.add(photoSection(child, name), nameSpan, chips, details);
        return card;
    }

    /**
     * The photo with a change button over its corner.
     */
    private Component photoSection(StudentMinDto child, String name) {
        Div wrapper = new Div();
        wrapper.addClassName("student-parent-card__photo-wrap");
        fillPhotoSection(wrapper, child, child.getImagePath(), name);
        return wrapper;
    }

    private void fillPhotoSection(Div wrapper, StudentMinDto child, String imagePath, String name) {
        wrapper.removeAll();
        wrapper.add(photo(child.getId(), imagePath, name));
        if (child.getId() == null || imageService == null) {
            return;
        }
        Button change = new Button(VaadinIcon.CAMERA.create());
        change.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        change.addClassName("student-parent-card__photo-change");
        change.setTooltipText(I18n.t("student.parents.photo.change"));
        change.setAriaLabel(I18n.t("student.parents.photo.change"));
        change.addClickListener(e -> new ImageCropperDialog(file -> uploadPhoto(wrapper, child, name, file)).open());
        wrapper.add(change);
    }

    private void uploadPhoto(Div wrapper, StudentMinDto child, String name, MultipartFile file) {
        try {
            ResponseEntity<StudentDto> response = imageService.uploadImage(child.getId(), file);
            if (response != null && response.getStatusCode().is2xxSuccessful()) {
                StudentDto updated = response.getBody();
                fillPhotoSection(wrapper, child, updated != null ? updated.getImagePath() : child.getImagePath(), name);
                Notification.show(I18n.t("student.parents.photo.updated"), 3000, Notification.Position.BOTTOM_END);
                return;
            }
        } catch (Exception ex) {
            log.warn("Failed to upload the photo of student {}", child.getId(), ex);
        }
        Notification.show(I18n.t("student.parents.photo.error"), 4000, Notification.Position.BOTTOM_END);
    }

    /**
     * Large, square, rounded photo: the downloaded image, else the static path, else a neutral placeholder.
     */
    private Component photo(Long studentId, String imagePath, String name) {
        StreamResource resource = downloadPhoto(studentId);
        if (resource != null || StringUtils.hasText(imagePath)) {
            Image image = new Image();
            if (resource != null) {
                image.setSrc(resource);
            } else {
                image.setSrc(imagePath);
            }
            image.setAlt(name);
            image.addClassName("student-parent-card__photo");
            return image;
        }
        Div placeholder = new Div(VaadinIcon.USER.create());
        placeholder.addClassNames("student-parent-card__photo", "student-parent-card__photo--empty");
        return placeholder;
    }

    private StreamResource downloadPhoto(Long studentId) {
        if (studentId == null || imageService == null) {
            return null;
        }
        try {
            ResponseEntity<Resource> response = imageService.downloadImage(studentId);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes.length > 0) {
                    return new StreamResource("student_" + studentId + ".jpg", () -> new ByteArrayInputStream(bytes));
                }
            }
        } catch (Exception ex) {
            log.warn("Failed to download the photo of student {}", studentId, ex);
        }
        return null;
    }
}
