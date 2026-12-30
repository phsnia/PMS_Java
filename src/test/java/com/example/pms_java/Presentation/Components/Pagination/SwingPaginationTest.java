package com.example.pms_java.Presentation.Components.Pagination;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SwingPaginationTest {

    @Test
    void showsBoundaryPagesAndCollapsesTheRest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SwingPagination pagination = new SwingPagination();
            assertThat(shown(pagination.count(0))).isEmpty();
            assertThat(shown(pagination.count(1))).isEqualTo("1");
            assertThat(shown(pagination.count(4))).isEqualTo("1 2 3 4");
            assertThat(shown(pagination.count(7))).isEqualTo("1 2 3 4 5 6 7");

            pagination.count(10);
            assertThat(shown(pagination.page(1))).isEqualTo("1 2 3 4 … 9 10");
            assertThat(shown(pagination.page(5))).isEqualTo("1 2 … 5 … 9 10");
            assertThat(shown(pagination.page(10))).isEqualTo("1 2 … 7 8 9 10");
            assertThat(shown(pagination.page(5).boundaryCount(1).siblingCount(1))).isEqualTo("1 … 4 5 6 … 10");
        });
    }

    @Test
    void onlyTheUserFiresOnChange() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<Integer> changes = new ArrayList<>();
            SwingPagination pagination = new SwingPagination().count(10).onChange(changes::add);

            pagination.page(3);
            assertThat(changes).isEmpty();

            button(pagination, 2).doClick();
            numbers(pagination).filter(c -> c instanceof AbstractButton b && b.getText().equals("9"))
                    .map(AbstractButton.class::cast).findFirst().orElseThrow().doClick();
            button(pagination, 0).doClick();
            assertThat(changes).containsExactly(4, 9, 8);
        });
    }

    @Test
    void clampsThePageAndDisablesTheArrowsAtTheEnds() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SwingPagination pagination = new SwingPagination().count(10);
            assertThat(button(pagination, 0).isEnabled()).isFalse();
            assertThat(button(pagination, 2).isEnabled()).isTrue();

            assertThat(pagination.page(99).page()).isEqualTo(10);
            assertThat(button(pagination, 2).isEnabled()).isFalse();
            assertThat(pagination.count(3).page()).isEqualTo(3);
            assertThat(pagination.count(0).page()).isEqualTo(1);

            pagination.count(5).page(2).setEnabled(false);
            assertThat(button(pagination, 0).isEnabled()).isFalse();
            assertThat(numbers(pagination)).noneMatch(Component::isEnabled);
            assertThatThrownBy(() -> pagination.page(0)).isInstanceOf(IllegalArgumentException.class);
        });
    }

    private static AbstractButton button(SwingPagination pagination, int index) {
        return (AbstractButton) pagination.peer().getComponent(index);
    }

    private static Stream<Component> numbers(SwingPagination pagination) {
        return Stream.of(((JPanel) pagination.peer().getComponent(1)).getComponents());
    }

    private static String shown(SwingPagination pagination) {
        return numbers(pagination)
                .map(c -> c instanceof JLabel label ? label.getText() : ((AbstractButton) c).getText())
                .collect(Collectors.joining(" "));
    }
}
