package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.i18n.I18n;

import java.util.function.IntConsumer;

final class EdyraPilotListPagination extends HorizontalLayout {

    private final Button previousButton = new Button(VaadinIcon.ANGLE_LEFT.create());
    private final Button nextButton = new Button(VaadinIcon.ANGLE_RIGHT.create());
    private final Span pageLabel = new Span();
    private IntConsumer pageChangeHandler = page -> {
    };
    private int currentPage;
    private int totalPages;
    private boolean loading;

    EdyraPilotListPagination() {
        setWidthFull();
        setPadding(false);
        setSpacing(true);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        addClassName("edyra-dashboard-list-pagination");

        previousButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        previousButton.getElement().setAttribute("aria-label",
                I18n.t("edyra.pilot.dashboard.pagination.previous"));
        nextButton.getElement().setAttribute("aria-label",
                I18n.t("edyra.pilot.dashboard.pagination.next"));
        pageLabel.getElement().setAttribute("aria-live", "polite");

        previousButton.addClickListener(event -> pageChangeHandler.accept(currentPage - 1));
        nextButton.addClickListener(event -> pageChangeHandler.accept(currentPage + 1));
        add(previousButton, pageLabel, nextButton);
        setPage(0, 0);
    }

    void setPageChangeHandler(IntConsumer pageChangeHandler) {
        this.pageChangeHandler = pageChangeHandler == null ? page -> {
        } : pageChangeHandler;
    }

    void setPage(int currentPage, int totalPages) {
        this.totalPages = Math.max(0, totalPages);
        this.currentPage = this.totalPages == 0
                ? 0
                : Math.max(0, Math.min(currentPage, this.totalPages - 1));
        pageLabel.setText(I18n.t("edyra.pilot.dashboard.pagination.page",
                this.totalPages == 0 ? 0 : this.currentPage + 1, this.totalPages));
        setVisible(this.totalPages > 1);
        updateButtons();
    }

    void setLoading(boolean loading) {
        this.loading = loading;
        updateButtons();
    }

    private void updateButtons() {
        previousButton.setEnabled(!loading && currentPage > 0);
        nextButton.setEnabled(!loading && currentPage + 1 < totalPages);
    }
}
