package com.example.pms_java.Presentation.Components.Layout;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import org.junit.jupiter.api.Test;

import static com.example.pms_java.Presentation.Components.Layout.Layouts.block;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.fixed;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.layOut;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.layOutAtWidth;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.longAlert;
import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class SwingGridTest {

    private static JPanel[] blocks(int count) {
        return java.util.stream.Stream.generate(() -> block(40, 20)).limit(count).toArray(JPanel[]::new);
    }

    private static SwingGrid grid(JPanel[] items, int... spans) {
        SwingGrid grid = new SwingGrid();
        for (int i = 0; i < items.length; i++) {
            grid.add(items[i], spans[i]);
        }
        return grid;
    }

    private static List<Rectangle> bounds(JPanel... items) {
        return Arrays.stream(items).map(JPanel::getBounds).toList();
    }

    @Test
    void itemsSpanColumnsAndStartNewRows() throws Exception {
        invokeAndWait(() -> {
            JPanel[] items = blocks(3);
            SwingGrid grid = grid(items, 6, 6, 12);
            layOut(grid.peer(), 600, 200);
            assertThat(bounds(items)).containsExactly(new Rectangle(0, 0, 300, 20),
                    new Rectangle(300, 0, 300, 20), new Rectangle(0, 20, 600, 20));

            layOut(grid.columns(4).peer(), 600, 200);
            assertThat(items).extracting(JPanel::getWidth).as("a larger span is a full row").containsOnly(600);
            assertThat(items).extracting(JPanel::getY).containsExactly(0, 20, 40);

            JPanel[] partial = blocks(2);
            layOut(grid(partial, 8, 6).peer(), 600, 200);
            assertThat(bounds(partial)).containsExactly(new Rectangle(0, 0, 400, 20), new Rectangle(0, 20, 300, 20));
        });
    }

    @Test
    void rejectsInvalidOptionsAndKeepsTheOldOnes() throws Exception {
        invokeAndWait(() -> {
            SwingGrid grid = new SwingGrid().gap(3, 4);
            assertThatIllegalArgumentException().isThrownBy(() -> grid.columns(0));
            assertThatIllegalArgumentException().isThrownBy(() -> grid.add(new JPanel(), 0));
            assertThatIllegalArgumentException().isThrownBy(() -> grid.gap(-1));
            assertThatIllegalArgumentException().isThrownBy(() -> grid.gap(1, -1));
            assertThatIllegalArgumentException().isThrownBy(() -> GridSize.of(6).from(Breakpoint.MD, 0));
            assertThatNullPointerException().isThrownBy(() -> grid.add(new JPanel(), null));
            assertThatNullPointerException().isThrownBy(() -> grid.align(null));
            assertThat(List.of(grid.columns(), grid.rowGap(), grid.columnGap(), grid.peer().getComponentCount()))
                    .containsExactly(12, 3, 4, 0);
        });
    }

    @Test
    void columnsLineUpAcrossRowsAtEveryWidth() throws Exception {
        invokeAndWait(() -> {
            JPanel[] items = blocks(9);
            SwingGrid grid = grid(items, 3, 3, 3, 3, 6, 6, 4, 4, 4).gap(5, 16);
            for (int width = 300; width < 340; width++) {
                layOut(grid.peer(), width, 200);
                assertThat(items[5].getX()).isEqualTo(items[2].getX());
                assertThat(items[2].getX() - items[1].getX() - items[1].getWidth()).isEqualTo(16);
                for (int last : new int[]{3, 5, 8}) {
                    assertThat(items[last].getX() + items[last].getWidth()).isEqualTo(width);
                }
            }
            assertThat(items[4].getY()).isEqualTo(25);
            assertThat(grid.peer().getPreferredSize().height).as("no gap at the outer edges").isEqualTo(70);
        });
    }

    @Test
    void itemsGrowOrKeepTheirNaturalWidth() throws Exception {
        invokeAndWait(() -> {
            JPanel[] items = blocks(3);
            SwingGrid grid = new SwingGrid().add(items[0]).add(items[1]).add(items[2]);
            layOut(grid.peer(), 600, 100);
            assertThat(bounds(items)).containsExactly(new Rectangle(0, 0, 200, 20),
                    new Rectangle(200, 0, 200, 20), new Rectangle(400, 0, 200, 20));

            JPanel label = block(70, 20);
            JPanel field = block(200, 20);
            layOut(new SwingGrid().gap(10).add(label, GridSize.auto()).add(field).peer(), 600, 100);
            assertThat(bounds(label, field)).containsExactly(new Rectangle(0, 0, 70, 20),
                    new Rectangle(80, 0, 520, 20));

            JPanel[] mixed = blocks(3);
            layOut(new SwingGrid().add(mixed[0], 6).add(mixed[1]).add(mixed[2]).peer(), 600, 100);
            assertThat(mixed).extracting(JPanel::getWidth).containsExactly(300, 150, 150);
        });
    }

    @Test
    void hiddenItemsTakeNoSpace() throws Exception {
        invokeAndWait(() -> {
            JPanel[] items = blocks(2);
            items[0].setVisible(false);
            layOut(grid(items, 6, 6).gap(10).peer(), 610, 100);
            assertThat(items[1].getBounds()).isEqualTo(new Rectangle(0, 0, 300, 20));
        });
    }

    @Test
    void sizesFollowTheWidthOfTheGrid() throws Exception {
        invokeAndWait(() -> {
            JPanel first = block(40, 20);
            JPanel second = block(40, 20);
            GridSize size = GridSize.of(12).from(Breakpoint.MD, 6);
            SwingGrid grid = new SwingGrid().add(first, size).add(second, size);
            layOut(grid.peer(), 899, 100);
            assertThat(second.getBounds()).isEqualTo(new Rectangle(0, 20, 899, 20));
            layOut(grid.peer(), 900, 100);
            assertThat(second.getBounds()).isEqualTo(new Rectangle(450, 0, 450, 20));

            GridSize steps = GridSize.of(12).from(Breakpoint.LG, GridSize.auto()).from(Breakpoint.SM, 4);
            assertThat(List.of(steps.at(0), steps.at(599), steps.at(600), steps.at(1199), steps.at(1200),
                    steps.at(3000))).containsExactly(12, 12, 4, 4, GridSize.AUTO, GridSize.AUTO);
            assertThat(GridSize.of(12).at(5000)).isEqualTo(12);
        });
    }

    @Test
    void rowsAreAsHighAsTheirHighestItem() throws Exception {
        invokeAndWait(() -> {
            JPanel low = block(40, 80);
            JPanel high = block(40, 120);
            JPanel capped = fixed(40, 30);
            SwingGrid grid = new SwingGrid().add(low).add(high).add(capped);
            layOut(grid.peer(), 600, 500);
            assertThat(List.of(low.getHeight(), high.getHeight(), capped.getHeight())).containsExactly(120, 120, 30);
            assertThat(capped.getWidth()).as("as wide as its columns").isEqualTo(200);

            layOut(grid.align(Align.CENTER).peer(), 600, 500);
            assertThat(low.getBounds()).isEqualTo(new Rectangle(0, 20, 200, 80));
            layOut(grid.align(Align.END).peer(), 600, 500);
            assertThat(low.getY()).isEqualTo(40);
        });
    }

    @Test
    void wrappedTextIsMeasuredAtTheWidthOfItsColumns() throws Exception {
        invokeAndWait(() -> {
            JComponent alert = longAlert();
            JPanel below = block(40, 20);
            JPanel grid = new SwingGrid().add(alert, 6).add(below, 12).peer();
            layOutAtWidth(grid, 800);
            assertThat(alert.getWidth()).isEqualTo(400);
            assertThat(alert.getHeight()).isEqualTo(alert.getPreferredSize().height);
            assertThat(below.getY()).isEqualTo(alert.getHeight());
            assertThat(grid.getHeight()).isEqualTo(below.getY() + 20);
        });
    }

    @Test
    void itemsInAScrollAreaStayReachableWhenItGetsNarrower() throws Exception {
        invokeAndWait(() -> {
            JPanel[] items = blocks(8);
            SwingGrid grid = new SwingGrid();
            for (JPanel item : items) {
                grid.add(item, GridSize.of(12).from(Breakpoint.SM, 3));
            }
            JScrollPane scroll = new JScrollPane(grid.peer());
            scroll.setBorder(null);
            for (int width : new int[]{800, 400}) {
                for (int pass = 0; pass < 3; pass++) {
                    layOut(scroll, width, 100);
                }
                assertThat(grid.peer().getHeight()).isEqualTo(items[7].getY() + items[7].getHeight());
                assertThat(grid.peer().getWidth()).isEqualTo(scroll.getViewport().getWidth());
            }
            assertThat(grid.peer().getHeight()).isEqualTo(160);
            assertThat(scroll.getVerticalScrollBar().isVisible()).isTrue();
        });
    }

    @Test
    void naturalWidthShowsEveryItemAtItsNaturalWidth() throws Exception {
        invokeAndWait(() -> {
            JPanel[] items = blocks(3);
            SwingGrid grid = new SwingGrid().gap(10).add(items[0], 3).add(items[1], 9).add(items[2]);
            Dimension preferred = grid.peer().getPreferredSize();
            layOut(grid.peer(), preferred.width, preferred.height);
            assertThat(items[0].getWidth()).isEqualTo(40);
            assertThat(preferred).isEqualTo(new Dimension(190, 50));
        });
    }
}
