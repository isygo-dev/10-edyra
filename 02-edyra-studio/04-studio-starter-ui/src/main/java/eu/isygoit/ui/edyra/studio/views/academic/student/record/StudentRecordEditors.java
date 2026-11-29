package eu.isygoit.ui.edyra.studio.views.academic.student.record;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.validation.CommonValidators;
import eu.isygoit.ui.edyra.studio.views.academic.student.dialog.StudentAcademicPickers;
import eu.isygoit.ui.edyra.studio.views.academic.student.dialog.StudentAnnexTables;
import eu.isygoit.ui.edyra.studio.views.academic.student.dialog.StudentParentsEditor;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Supplier;

/**
 * Per-section editors of the student record. Each one is filled from the current student when the section enters edit
 * mode and copies only its own fields back on save (same fields and validations as the update dialog).
 */
@Slf4j
final class StudentRecordEditors {

    private StudentRecordEditors() {
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static boolean invalid(String messageKey) {
        AppNotifications.error(I18n.t(messageKey));
        return false;
    }

    static RecordSection.Editor identity(Supplier<StudentDto> target) {
        StudentDto studentDto = target.get();

        TextField code = new TextField(I18n.t("student.field.code"));
        code.setReadOnly(true);
        code.setValue(nvl(studentDto.getCode()));

        ComboBox<String> title = AnnexPickers.picker("student.field.title", "student.field.title.placeholder",
                StudentAnnexTables.STUDENT_CIVILITY);
        AnnexPickers.select(title, studentDto.getTitle());

        ComboBox<IEnumGender.Types> gender = new ComboBox<>(I18n.t("student.field.gender"));
        gender.setItems(IEnumGender.Types.values());
        gender.setItemLabelGenerator(g -> I18n.t("student.gender." + g.name()));
        gender.setValue(studentDto.getGender());

        TextField firstName = required("student.field.first.name", "student.field.first.name.placeholder");
        firstName.setValue(nvl(studentDto.getFirstName()));
        TextField lastName = required("student.field.last.name", "student.field.last.name.placeholder");
        lastName.setValue(nvl(studentDto.getLastName()));

        DatePicker birthDate = new DatePicker(I18n.t("student.field.birth.date"));
        MaskedDatePicker.applyMask(birthDate);
        birthDate.setMax(LocalDate.now());
        birthDate.setValue(studentDto.getBirthDate());

        TextField birthPlace = new TextField(I18n.t("student.field.birth.place"));
        birthPlace.setPlaceholder(I18n.t("student.field.birth.place.placeholder"));
        birthPlace.setValue(nvl(studentDto.getBirthPlace()));

        TextField nationalId = new TextField(I18n.t("student.field.national.id"));
        nationalId.setValue(nvl(studentDto.getNationalId()));
        TextField nationality = new TextField(I18n.t("student.field.nationality"));
        nationality.setValue(nvl(studentDto.getNationality()));

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(code, title);
        form.add(gender, firstName);
        form.add(lastName, birthDate);
        form.add(birthPlace, nationalId);
        form.add(nationality, 2);

        return RecordSection.Editor.of(form, dto -> {
            if (firstName.getValue().isBlank()) {
                return invalid("student.error.first.name.required");
            }
            if (lastName.getValue().isBlank()) {
                return invalid("student.error.last.name.required");
            }
            dto.setTitle(title.getValue());
            dto.setFirstName(firstName.getValue().trim());
            dto.setLastName(lastName.getValue().trim());
            dto.setGender(gender.getValue());
            dto.setBirthDate(birthDate.getValue());
            dto.setBirthPlace(birthPlace.getValue());
            dto.setNationalId(nationalId.getValue());
            dto.setNationality(nationality.getValue());
            return true;
        }, target);
    }

    static RecordSection.Editor contact(Supplier<StudentDto> target) {
        StudentDto studentDto = target.get();

        EmailField email = new EmailField(I18n.t("student.field.email"));
        email.setRequired(true);
        email.setPlaceholder(I18n.t("student.field.email.placeholder"));
        email.setValue(nvl(studentDto.getEmail()));

        PhoneField phone = new PhoneField(I18n.t("student.field.phone"));
        phone.setPlaceholder(I18n.t("student.field.phone.placeholder"));
        phone.setValue(nvl(studentDto.getPhone()));

        TextField address = new TextField(I18n.t("student.field.address"));
        address.setValue(nvl(studentDto.getAddress()));
        TextField city = new TextField(I18n.t("student.field.city"));
        city.setValue(nvl(studentDto.getCity()));
        TextField postalCode = new TextField(I18n.t("student.field.postal.code"));
        postalCode.setValue(nvl(studentDto.getPostalCode()));
        TextField country = new TextField(I18n.t("student.field.country"));
        country.setValue(nvl(studentDto.getCountry()));

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(email, phone);
        form.add(address, 2);
        form.add(city, postalCode);
        form.add(country, 2);

        return RecordSection.Editor.of(form, dto -> {
            if (email.getValue().isBlank()) {
                return invalid("student.error.email.required");
            }
            if (CommonValidators.email("Invalid email address")
                    .apply(email.getValue(), null).isError()) {
                AppNotifications.error("Invalid email address");
                return false;
            }
            if (!phone.getValue().isBlank()
                    && CommonValidators.phone("Invalid phone number")
                    .apply(phone.getValue(), null).isError()) {
                AppNotifications.error("Invalid phone number");
                return false;
            }
            dto.setEmail(email.getValue().trim());
            dto.setPhone(phone.getValue());
            dto.setAddress(address.getValue());
            dto.setCity(city.getValue());
            dto.setPostalCode(postalCode.getValue());
            dto.setCountry(country.getValue());
            return true;
        }, target);
    }

    static RecordSection.Editor academic(Supplier<StudentDto> target,
                                         SchoolLevelServiceApi levelService,
                                         SchoolClassServiceApi classService) {
        StudentDto studentDto = target.get();

        ComboBox<String> category = AnnexPickers.picker("student.field.category", "student.field.category.placeholder",
                StudentAnnexTables.STUDENT_CATEGORY);
        AnnexPickers.select(category, studentDto.getStudentCategory());

        ComboBox<IEnumStudentStatus.Types> status = new ComboBox<>(I18n.t("student.field.status"));
        status.setItems(IEnumStudentStatus.Types.values());
        status.setItemLabelGenerator(v -> I18n.t("student.status." + v.name()));
        status.setRequired(true);
        status.setValue(studentDto.getStatus());
        // Moved by the workflow (Change status action), never edited here.
        status.setReadOnly(true);

        ComboBox<String> previousSchool = AnnexPickers.picker("student.field.previous.school",
                "student.field.previous.school.placeholder", StudentAnnexTables.PREVIOUS_SCHOOL);
        AnnexPickers.select(previousSchool, studentDto.getPreviousSchool());

        ComboBox<String> previousClass = AnnexPickers.picker("student.field.previous.class",
                "student.field.previous.class.placeholder", StudentAnnexTables.PREVIOUS_CLASS);
        AnnexPickers.select(previousClass, studentDto.getPreviousClass());

        MultiSelectComboBox<SchoolLevelMinDto> levels = StudentAcademicPickers.levelPicker(levelService);
        StudentAcademicPickers.selectLevels(levels, studentDto.getLevels());
        MultiSelectComboBox<SchoolClassMinDto> classes = StudentAcademicPickers.classPicker(classService);
        StudentAcademicPickers.selectClasses(classes, studentDto.getClasses());

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(category, status);
        form.add(previousSchool, previousClass);
        form.add(levels, 2);
        form.add(classes, 2);

        return RecordSection.Editor.of(form, dto -> {
            if (status.getValue() == null) {
                return invalid("student.error.status.required");
            }
            dto.setStudentCategory(category.getValue());
            dto.setStatus(status.getValue());
            dto.setPreviousSchool(previousSchool.getValue());
            dto.setPreviousClass(previousClass.getValue());
            dto.setLevels(StudentAcademicPickers.toLevelDtos(levels.getSelectedItems()));
            dto.setClasses(StudentAcademicPickers.toClassDtos(classes.getSelectedItems()));
            return true;
        }, target);
    }

    static RecordSection.Editor family(Supplier<StudentDto> target, ParentFacadeServiceApi parentService) {
        StudentParentsEditor editor = new StudentParentsEditor(parentService);
        editor.setValue(target.get().getParents());

        VerticalLayout layout = StudioDialogLayout.stack();
        layout.setPadding(false);
        layout.add(StudioDialogLayout.help(I18n.t("student.parents.help")), editor);

        return RecordSection.Editor.of(layout, dto -> {
            dto.setParents(editor.getValue());
            return true;
        }, target);
    }

    static RecordSection.Editor learning(Supplier<StudentDto> target) {
        StudentDto studentDto = target.get();

        MultiSelectComboBox<IEnumLanguage.Types> languages =
                new MultiSelectComboBox<>(I18n.t("student.field.languages"));
        languages.setItems(IEnumLanguage.Types.values());
        languages.setItemLabelGenerator(l -> I18n.t("language." + l.name()));
        languages.setWidthFull();
        languages.setValue(studentDto.getLanguages() == null ? new HashSet<>() : new HashSet<>(studentDto.getLanguages()));

        Checkbox hasSpecialNeeds = new Checkbox(I18n.t("student.field.has.special.needs"));
        hasSpecialNeeds.setValue(Boolean.TRUE.equals(studentDto.getHasSpecialNeeds()));
        TextArea specialNeeds = StudioDialogLayout.tall(new TextArea(I18n.t("student.field.special.needs.description")));
        specialNeeds.setValue(nvl(studentDto.getSpecialNeedsDescription()));

        Checkbox hasScholarship = new Checkbox(I18n.t("student.field.has.scholarship"));
        hasScholarship.setValue(Boolean.TRUE.equals(studentDto.getHasScholarship()));
        TextField scholarshipReference = new TextField(I18n.t("student.field.scholarship.reference"));
        scholarshipReference.setValue(nvl(studentDto.getScholarshipReference()));

        TextField bloodType = new TextField(I18n.t("student.field.blood.type"));
        bloodType.setPlaceholder(I18n.t("student.field.blood.type.placeholder"));
        bloodType.setValue(nvl(studentDto.getBloodType()));
        MultiSelectComboBox<String> allergies = AnnexPickers.multiPicker("student.field.allergies",
                "student.field.allergies.placeholder", StudentAnnexTables.ALLERGY);
        allergies.setWidthFull();
        AnnexPickers.selectAll(allergies, studentDto.getAllergies());
        TextArea medicalNotes = StudioDialogLayout.tall(new TextArea(I18n.t("student.field.medical.notes")));
        medicalNotes.setValue(nvl(studentDto.getMedicalNotes()));

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(languages, 2);
        form.add(hasSpecialNeeds, bloodType);
        form.add(specialNeeds, 2);
        form.add(hasScholarship, scholarshipReference);
        form.add(allergies, 2);
        form.add(medicalNotes, 2);

        return RecordSection.Editor.of(form, dto -> {
            dto.setLanguages(languages.getValue() == null ? List.of() : List.copyOf(languages.getValue()));
            dto.setHasSpecialNeeds(hasSpecialNeeds.getValue());
            dto.setSpecialNeedsDescription(specialNeeds.getValue());
            dto.setHasScholarship(hasScholarship.getValue());
            dto.setScholarshipReference(scholarshipReference.getValue());
            dto.setBloodType(bloodType.getValue());
            dto.setAllergies(List.copyOf(allergies.getValue()));
            dto.setMedicalNotes(medicalNotes.getValue());
            return true;
        }, target);
    }

    static RecordSection.Editor notes(Supplier<StudentDto> target) {
        TextArea notes = StudioDialogLayout.tall(new TextArea(I18n.t("student.field.notes")));
        notes.setValue(nvl(target.get().getNotes()));
        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(notes, 2);
        return RecordSection.Editor.of(form, dto -> {
            dto.setNotes(notes.getValue());
            return true;
        }, target);
    }

    /**
     * Primary document and attachments. Like the update dialog, files are staged and sent on save; deleting an
     * attachment is immediate. The uploads happen in {@code apply}, which fails (keeping the section in edit mode)
     * when one of them does.
     */
    static RecordSection.Editor documents(Supplier<StudentDto> target, StudentFacadeServiceApi service) {
        StudentDto studentDto = target.get();
        Long id = studentDto.getId();

        OneFilesManager singleFileManager = OneFilesManager.create()
                .dropLabel(I18n.t("student.upload.drop.single.replace"))
                .staging(true)
                .maxFileSize(StudioUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(StudioUploads.DOCUMENT_MIME_TYPES)
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateFileCategory(id, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .downloader((fileId, version) -> service.downloadFile(id, null))
                .build();
        if (StringUtils.hasText(studentDto.getOriginalFileName())) {
            singleFileManager.setFile(studentDto);
        }

        AdditionalFilesManager<StudentLinkedFileDto> multi = AdditionalFilesManager.<StudentLinkedFileDto>empty()
                .dropLabel(I18n.t("student.upload.drop.multi"))
                .staging(true)
                .maxFileSize(StudioUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(StudioUploads.DOCUMENT_MIME_TYPES)
                .downloader((fileId, version) -> service.download(id, fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateAdditionalFileCategory(id, fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response = service.deleteAdditionalFile(id, fileId);
                    return response != null
                            && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(files -> target.get().setAdditionalFiles(files))
                .build();
        multi.setFiles(studentDto.getAdditionalFiles() == null ? new ArrayList<>() : new ArrayList<>(studentDto.getAdditionalFiles()));

        VerticalLayout layout = StudioDialogLayout.stack();
        layout.setPadding(false);
        layout.add(
                StudioDialogLayout.section(I18n.t("student.field.primary.document"), VaadinIcon.FILE_TEXT_O),
                StudioDialogLayout.help(I18n.t("student.field.primary.document.help")), singleFileManager,
                StudioDialogLayout.section(I18n.t("student.field.additional.files"), VaadinIcon.FILE),
                StudioDialogLayout.help(I18n.t("student.field.additional.files.help")), multi);

        return RecordSection.Editor.of(layout, dto -> {
            int failures = 0;
            if (singleFileManager.isMarkedForDeletion() && singleFileManager.getPendingFile() == null) {
                try {
                    service.deleteFile(id);
                    dto.setOriginalFileName(null);
                } catch (Exception ex) {
                    failures++;
                    log.warn("Single file delete failed for student {}", id, ex);
                }
            }
            if (singleFileManager.getPendingFile() != null) {
                try {
                    ResponseEntity<StudentDto> response =
                            service.uploadFile(id, singleFileManager.getPendingFile().toMultipartFile());
                    singleFileManager.getPendingFile().storeSingleCategory(cat -> service.updateFileCategory(id, cat));
                    if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                        failures++;
                    }
                } catch (Exception ex) {
                    failures++;
                    log.warn("Single file upload failed for student {}", id, ex);
                }
            }
            for (LinkedFilesSupport.PendingFile pending : multi.getPendingFiles()) {
                try {
                    ResponseEntity<List<StudentLinkedFileDto>> response =
                            service.uploadAdditionalFile(id, pending.toMultipartFile());
                    pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(id, fid, cat));
                    if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                        failures++;
                    }
                } catch (Exception ex) {
                    failures++;
                    log.warn("Attachment upload failed for student {}", id, ex);
                }
            }
            if (failures == 0) {
                multi.clearPendingFiles();
                return true;
            }
            return invalid("record.save.error");
        }, target);
    }

    private static TextField required(String labelKey, String placeholderKey) {
        TextField field = new TextField(I18n.t(labelKey));
        field.setRequired(true);
        field.setPlaceholder(I18n.t(placeholderKey));
        field.setClearButtonVisible(true);
        return field;
    }
}