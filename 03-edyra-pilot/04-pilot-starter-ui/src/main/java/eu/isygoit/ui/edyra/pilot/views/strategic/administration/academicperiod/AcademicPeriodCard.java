package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
public class AcademicPeriodCard extends BaseCard<AdministrationView, Void> {

    private final AcademicPeriodDto period;
    private final AcademicPeriodFacadeServiceApi service;   // nullable — Optional
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public AcademicPeriodCard(AdministrationView parentView,
                              AcademicPeriodDto period,
                              Runnable onRefresh) {
        this(parentView, period, null, onRefresh);
    }

    public AcademicPeriodCard(AdministrationView parentView,
                              AcademicPeriodDto period,
                              AcademicPeriodFacadeServiceApi service,
                              Runnable onRefresh) {
        super(parentView, null);
        this.period = period;
        this.service = service;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    private static VaadinIcon iconForType(IEnumAcademicPeriodType.Types type) {
        return switch (type) {
            case YEAR -> VaadinIcon.CALENDAR;
            case SEMESTER, TRIMESTER, QUARTER, TERM, BIMESTER -> VaadinIcon.CALENDAR_CLOCK;
            case MODULE -> VaadinIcon.PUZZLE_PIECE;
        };
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Icon leadingIcon = buildTypeIcon();
        titleRow.add(leadingIcon);

        Span nameSpan = buildTitleSpan(period.getName(), period.getName());
        nameSpan.addClassName("card__title");
        titleRow.add(nameSpan);

        if (period.getCode() != null && !period.getCode().isBlank()) {
            Span codeChip = new Span(period.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            codeChip.getElement().setAttribute("title", I18n.t("period.field.code"));
            titleRow.add(codeChip);
        }

        if (period.getType() != null) {
            Span typeChip = new Span(translateType(period.getType()));
            typeChip.addClassName("status-chip");
            typeChip.addClassName("status-chip--info");
            typeChip.getElement().setAttribute("title", I18n.t("period.field.type"));
            titleRow.add(typeChip);
        }

        boolean active = Boolean.TRUE.equals(period.getActive());
        String activeLabel = active ? I18n.t("common.active") : I18n.t("common.inactive");
        titleRow.add(buildActiveChip(activeLabel, active));

        titleRow.expand(nameSpan);
        return titleRow;
    }

    private Icon buildTypeIcon() {
        IEnumAcademicPeriodType.Types type = period.getType();
        VaadinIcon v = (type != null) ? iconForType(type) : VaadinIcon.CALENDAR;
        Icon icon = v.create();
        icon.addClassName("card__title-icon");
        return icon;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("period.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(period));

        Button editBtn = createEditButton(I18n.t("period.edit.tooltip"),
                () -> parentView.openPeriodUpdateDialog(period));

        Button toggleBtn = createToggleButton(
                period.getActive(),
                I18n.t("period.toggle.enable.tooltip"),
                I18n.t("period.toggle.disable.tooltip"),
                () -> parentView.toggleActivePeriod(period)
        );

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("period.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deletePeriod(period));

        return List.of(detailsBtn, editBtn, toggleBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(
                VaadinIcon.BOOK,
                I18n.t("period.field.schoolYear"),
                safeText(period.getSchoolYear())
        ));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String start = period.getStartDate() != null ? period.getStartDate().format(fmt) : "-";
        String end = period.getEndDate() != null ? period.getEndDate().format(fmt) : "-";

        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("period.field.start"), start));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("period.field.end"), end));

        bodyContainer.add(createInfoRow(
                VaadinIcon.FILE,
                I18n.t("period.files"),
                String.valueOf(getFileCount())
        ));
    }

    /**
     * The min DTO returned by the list endpoint carries no {@code additionalFiles}.
     * If we have a service, lazily re-fetch the full DTO to render an accurate count;
     * otherwise fall back to whatever the DTO provides.
     */
    private int getFileCount() {
        if (period.getAdditionalFiles() != null && !period.getAdditionalFiles().isEmpty()) {
            return period.getAdditionalFiles().size();
        }
        if (service == null || period.getId() == null) {
            return period.getAdditionalFiles() != null ? period.getAdditionalFiles().size() : 0;
        }
        try {
            var response = service.findById(period.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null
                    && response.getBody().getAdditionalFiles() != null) {
                return response.getBody().getAdditionalFiles().size();
            }
        } catch (Exception ex) {
            log.warn("Failed to fetch file count for academic period {}", period.getId(), ex);
        }
        return 0;
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName("card__row-value");
        valueSpan.getElement().setAttribute("title", value);

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private Span buildActiveChip(String label, boolean active) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName(active ? "status-chip--active" : "status-chip--inactive");
        return chip;
    }

    private String translateType(IEnumAcademicPeriodType.Types type) {
        return I18n.t("academic.period.type." + type.name().toLowerCase());
    }

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}