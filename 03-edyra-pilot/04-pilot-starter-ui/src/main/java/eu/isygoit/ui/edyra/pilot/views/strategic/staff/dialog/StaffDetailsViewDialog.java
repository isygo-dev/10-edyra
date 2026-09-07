package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class StaffDetailsViewDialog extends DetailsViewDialog {

    private final StaffDto dto;

    public StaffDetailsViewDialog(StaffDto dto) {
        super(I18n.t("staff.dialog.details.title", dto.getFirstName() + " " + dto.getLastName()));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("95%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // ── Identification ────────────────────────────────────────────
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("staff.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("staff.field.code"), dto.getCode());
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("staff.field.firstName"), dto.getFirstName());
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("staff.field.lastName"), dto.getLastName());
        addFieldToGrid(idGrid, VaadinIcon.GROUP, I18n.t("staff.field.role"), I18n.t("staff.role." + dto.getRole().name()));
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.status"), I18n.t("staff.status." + dto.getStatus().name()));
        content.add(createSection(I18n.t("staff.dialog.details.section.identification"), idGrid));

        // ── Contact ───────────────────────────────────────────────────
        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("staff.field.email"), dto.getEmail());
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("staff.field.phone"), dto.getPhone());
        content.add(createSection(I18n.t("staff.dialog.details.section.contact"), contactGrid));

        // ── Employment ────────────────────────────────────────────────
        Div employGrid = createDetailGrid();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String hireDate = dto.getHireDate() != null ? dto.getHireDate().format(formatter) : "-";
        addFieldToGrid(employGrid, VaadinIcon.CALENDAR, I18n.t("staff.field.hireDate"), hireDate);
        addFieldToGrid(employGrid, VaadinIcon.BUILDING, I18n.t("staff.field.department"), dto.getDepartment() != null ? dto.getDepartment() : "-");
        String contract = dto.getContractType() != null ? I18n.t("staff.contract." + dto.getContractType().name()) : "-";
        addFieldToGrid(employGrid, VaadinIcon.FILE, I18n.t("staff.field.contractType"), contract);
        String workload = dto.getWorkload() != null ? String.format("%.1f h/w", dto.getWorkload()) : "-";
        addFieldToGrid(employGrid, VaadinIcon.CLOCK, I18n.t("staff.field.workload"), workload);
        content.add(createSection(I18n.t("staff.dialog.details.section.employment"), employGrid));

        // ── Additional ────────────────────────────────────────────────
        Div additionalGrid = createDetailGrid();
        addFieldToGrid(additionalGrid, VaadinIcon.GRAB, I18n.t("staff.field.qualifications"), dto.getQualifications() != null ? dto.getQualifications() : "-");
        String leaveDays = dto.getRemainingLeaveDays() != null ? dto.getRemainingLeaveDays() + " days" : "-";
        addFieldToGrid(additionalGrid, VaadinIcon.CALENDAR, I18n.t("staff.field.remainingLeave"), leaveDays);
        String trainings = (dto.getTrainings() != null && !dto.getTrainings().isEmpty()) ? String.join(", ", dto.getTrainings()) : "-";
        addFieldToGrid(additionalGrid, VaadinIcon.BOOK, I18n.t("staff.field.trainings"), trainings);
        addFieldToGrid(additionalGrid, VaadinIcon.COMMENT, I18n.t("staff.field.notes"), dto.getNotes() != null ? dto.getNotes() : "-");
        content.add(createSection(I18n.t("staff.dialog.details.section.additional"), additionalGrid));

        add(content);
    }
}