package eu.isygoit.ui.edyra.vue.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class ResourcesStats extends AbstractStatSection {

    private StatCard libraryItemsCard;
    private StatCard courseMaterialsCard;
    private StatCard activitiesSubscribedCard;
    private StatCard transportBookingsCard;

    public ResourcesStats() {
        super("edyra.vue.stats.section.resources");

        libraryItemsCard = addCard(VaadinIcon.BOOK, StatCard.Variant.NEUTRAL,
                "edyra.vue.stats.library.items", "edyra.vue.stats.library.items.tooltip");
        courseMaterialsCard = addCard(VaadinIcon.FILE_TEXT, StatCard.Variant.NEUTRAL,
                "edyra.vue.stats.course.materials", "edyra.vue.stats.course.materials.tooltip");
        activitiesSubscribedCard = addCard(VaadinIcon.SUBSCRIPT, StatCard.Variant.SUCCESS,
                "edyra.vue.stats.activities.subscribed", "edyra.vue.stats.activities.subscribed.tooltip");
        transportBookingsCard = addCard(VaadinIcon.BUS, StatCard.Variant.PRIMARY,
                "edyra.vue.stats.transport.bookings", "edyra.vue.stats.transport.bookings.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(libraryItemsCard, String.valueOf(30 + random.nextInt(50)));
        setCardTrend(libraryItemsCard, "+10", StatCard.Trend.UP);

        setCardValue(courseMaterialsCard, String.valueOf(20 + random.nextInt(30)));
        setCardTrend(courseMaterialsCard, "+5", StatCard.Trend.UP);

        setCardValue(activitiesSubscribedCard, String.valueOf(3 + random.nextInt(7)));
        setCardTrend(activitiesSubscribedCard, "+2", StatCard.Trend.UP);

        setCardValue(transportBookingsCard, String.valueOf(5 + random.nextInt(10)));
        setCardTrend(transportBookingsCard, "+1", StatCard.Trend.UP);
    }
}