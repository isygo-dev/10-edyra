package eu.isygoit.ui.edyra.studio.views.academic.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.RoomUtilizationRowDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.List;

public class RoomUtilizationCard extends BaseCard<RoomUtilizationView, Void> {

    private final RoomUtilizationRowDto row;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RoomUtilizationCard(RoomUtilizationView parentView, RoomUtilizationRowDto row) {
        super(parentView, null);
        this.row = row;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout title = new HorizontalLayout();
        title.setAlignItems(FlexComponent.Alignment.CENTER);
        title.setSpacing(true);
        title.addClassName("card__title-row");
        title.add(buildTitleSpan(parentView.roomLabel(row), parentView.roomLabel(row)));
        footerStatusTag = (row.getRoomStatus() == null
                ? StudioEnumTag.ofLabel(parentView.unavailable(), "UNKNOWN")
                : StudioEnumTag.of(row.getRoomStatus(), "room.status"));
        return title;
    }

    @Override
    protected List<Button> buildActionButtons() {
        return List.of();
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        addRow(VaadinIcon.BUILDING, I18n.t("room.utilization.column.building"),
                parentView.valueOrUnavailable(row.getBuilding()));
        addRow(VaadinIcon.MAP_MARKER, I18n.t("room.utilization.column.site"),
                parentView.valueOrUnavailable(row.getSiteName()));
        addRow(VaadinIcon.TAG, I18n.t("room.utilization.column.type"),
                row.getType() == null ? parentView.unavailable()
                        : I18n.t("room.type." + row.getType().name()));
        addRow(VaadinIcon.USERS, I18n.t("room.utilization.column.capacity"),
                row.getCapacity() == null ? parentView.unavailable() : row.getCapacity().toString());
        addRow(VaadinIcon.COGS, I18n.t("room.utilization.column.equipment"),
                parentView.equipmentSummary(row));
        addRow(VaadinIcon.CALENDAR, I18n.t("room.utilization.column.scheduled.now"),
                parentView.scheduledNow(row.getScheduledNow()));
        addRow(VaadinIcon.CLOCK, I18n.t("room.utilization.column.active.hours"),
                parentView.hours(row, row.getActivePlannedHours()));
        addRow(VaadinIcon.CLOCK, I18n.t("room.utilization.column.draft.hours"),
                parentView.hours(row, row.getDraftPlannedHours()));
        addRow(VaadinIcon.CLOCK, I18n.t("room.utilization.column.available.hours"),
                row.isAvailabilityAvailable()
                        ? I18n.t("room.utilization.hours", row.getAvailableHours().toPlainString())
                        : parentView.unavailable());
        addRow(VaadinIcon.CHART, I18n.t("room.utilization.column.time.rate"),
                parentView.rate(row.isTimeUtilizationAvailable(), row.getActiveTimeUtilizationPercent()));
        addRow(VaadinIcon.CHART, I18n.t("room.utilization.column.seat.rate"),
                parentView.rate(row.isSeatHourUtilizationAvailable(), row.getActiveSeatHourUtilizationPercent()));
    }

    private void addRow(VaadinIcon icon, String label, String rawValue) {
        HorizontalLayout line = new HorizontalLayout();
        line.setAlignItems(FlexComponent.Alignment.CENTER);
        line.setSpacing(true);
        line.setWidthFull();
        line.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span value = new Span(rawValue == null || rawValue.isBlank()
                ? parentView.unavailable() : rawValue);
        value.addClassName(LumoUtility.FontSize.XSMALL);
        value.addClassName("card__row-value");
        value.setTitle(value.getText());
        line.add(iconComponent, labelSpan, value);
        line.expand(value);
        bodyContainer.add(line);
    }
}
