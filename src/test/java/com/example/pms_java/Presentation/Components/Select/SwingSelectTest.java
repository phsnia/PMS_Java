package com.example.pms_java.Presentation.Components.Select;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.TokyoNightTheme;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenuItem;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;

class SwingSelectTest {

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(ThemeManager::reset);
    }

    @Test
    void defaultsAndProgrammaticStateDoNotFireChange() throws Exception {
        onEdt(() -> {
            List<List<String>> changes = new ArrayList<>();
            SwingSelect select = new SwingSelect("A", "B", "C").onChange(changes::add);

            assertThat(select.optionCount()).isEqualTo(3);
            assertThat(select.selected()).isNull();
            assertThat(select.selectedValues()).isEmpty();
            assertThat(select.isMultiple()).isFalse();
            assertThat(select.label()).isEmpty();
            assertThat(select.placeholder()).isEmpty();
            assertThat(select.isRequired()).isFalse();
            assertThat(select.variant()).isEqualTo(SelectVariant.OUTLINED);
            assertThat(select.size()).isEqualTo(SelectSize.MEDIUM);
            assertThat(select.isAutoWidth()).isFalse();
            assertThat(select.error()).isNull();
            assertThat(select.isEnabled()).isTrue();
            assertThat(select.isOpen()).isFalse();

            select.option("b2", "B two");
            assertThat(select.optionCount()).isEqualTo(4);
            select.option("B", "Bee");
            assertThat(select.optionCount()).isEqualTo(4);

            select.label("Choice").placeholder("Pick one").required(true)
                    .variant(SelectVariant.FILLED).size(SelectSize.SMALL).autoWidth(true);
            assertThat(select.label()).isEqualTo("Choice");
            assertThat(select.placeholder()).isEqualTo("Pick one");
            assertThat(select.isRequired()).isTrue();
            assertThat(select.variant()).isEqualTo(SelectVariant.FILLED);
            assertThat(select.size()).isEqualTo(SelectSize.SMALL);
            assertThat(select.isAutoWidth()).isTrue();

            select.value("B");
            assertThat(select.selected()).isEqualTo("B");
            assertThat(select.selectedValues()).containsExactly("B");
            select.value("missing");
            assertThat(select.selected()).isNull();
            select.values("A", "C");
            assertThat(select.selected()).isEqualTo("A");
            assertThat(select.selectedValues()).containsExactly("A");
            assertThat(changes).isEmpty();

            select.setError("Required");
            assertThat(select.error()).isEqualTo("Required");
            assertThat(select.peer().getToolTipText()).isEqualTo("Required");
            select.setError(" ");
            assertThat(select.error()).isNull();
            assertThat(select.peer().getToolTipText()).isNull();
        });
    }

    @Test
    void popupClickSelectsSingleValueAndControlsOpenCallbacks() throws Exception {
        onEdt(() -> {
            List<List<String>> changes = new ArrayList<>();
            AtomicInteger opens = new AtomicInteger();
            AtomicInteger closes = new AtomicInteger();
            SwingSelect select = new SwingSelect("A", "B")
                    .option("c", "Third")
                    .onChange(changes::add)
                    .onOpen(opens::incrementAndGet)
                    .onClose(closes::incrementAndGet);

            select.peer().doClick();
            assertThat(select.isOpen()).isTrue();
            assertThat(opens).hasValue(1);
            assertThat(select.popupMenu().getComponentCount()).isEqualTo(3);
            assertThat(((JMenuItem) select.popupMenu().getComponent(0)).getText()).isEqualTo("A");
            assertThat(((JMenuItem) select.popupMenu().getComponent(2)).getText()).isEqualTo("Third");

            ((JMenuItem) select.popupMenu().getComponent(1)).doClick();
            assertThat(select.selected()).isEqualTo("B");
            assertThat(changes).containsExactly(List.of("B"));
            assertThat(select.isOpen()).isFalse();
            assertThat(closes).hasValue(1);

            select.open(true).open(true);
            assertThat(opens).hasValue(2);
            ((JMenuItem) select.popupMenu().getComponent(1)).doClick();
            assertThat(changes).containsExactly(List.of("B"));
            assertThat(closes).hasValue(2);

            select.open(false).open(false);
            assertThat(closes).hasValue(2);

            select.setEnabled(false);
            select.peer().doClick();
            assertThat(select.isOpen()).isFalse();
            assertThat(opens).hasValue(2);
        });
    }

    @Test
    void multipleModeTogglesItemsAndStaysOpen() throws Exception {
        onEdt(() -> {
            List<List<String>> changes = new ArrayList<>();
            AtomicInteger closes = new AtomicInteger();
            SwingSelect select = new SwingSelect("A", "B", "C")
                    .multiple(true)
                    .values("A")
                    .onChange(changes::add)
                    .onClose(closes::incrementAndGet);

            assertThat(select.isMultiple()).isTrue();
            assertThat(select.selectedValues()).containsExactly("A");
            assertThat(changes).isEmpty();

            select.peer().doClick();
            assertThat(select.isOpen()).isTrue();
            JCheckBoxMenuItem first = (JCheckBoxMenuItem) select.popupMenu().getComponent(0);
            JCheckBoxMenuItem second = (JCheckBoxMenuItem) select.popupMenu().getComponent(1);
            assertThat(first.isSelected()).isTrue();
            assertThat(second.isSelected()).isFalse();

            second.doClick();
            assertThat(select.selectedValues()).containsExactly("A", "B");
            assertThat(select.isOpen()).isTrue();
            assertThat(second.isSelected()).isTrue();
            assertThat(changes).containsExactly(List.of("A", "B"));

            first.doClick();
            assertThat(select.selectedValues()).containsExactly("B");
            assertThat(select.isOpen()).isTrue();
            assertThat(first.isSelected()).isFalse();
            assertThat(changes).containsExactly(List.of("A", "B"), List.of("B"));

            select.open(false);
            assertThat(closes).hasValue(1);
            assertThat(select.selectedValues()).containsExactly("B");

            select.multiple(false);
            assertThat(select.selected()).isEqualTo("B");
            assertThat(select.popupMenu().getComponent(0)).isInstanceOf(JMenuItem.class);
            assertThat(select.popupMenu().getComponent(0)).isNotInstanceOf(JCheckBoxMenuItem.class);
        });
    }

    @Test
    void sizesLabelsAndAutoWidthAffectPreferredSize() throws Exception {
        onEdt(() -> {
            SwingSelect medium = new SwingSelect("A");
            assertThat(medium.peer().getPreferredSize().height).isEqualTo(56);
            assertThat(medium.peer().getPreferredSize().width).isEqualTo(220);

            medium.size(SelectSize.SMALL);
            assertThat(medium.peer().getPreferredSize().height).isEqualTo(40);

            SwingSelect fixedShort = new SwingSelect("A");
            SwingSelect fixedLong = new SwingSelect("A medium length option");
            assertThat(fixedShort.peer().getPreferredSize().width)
                    .isEqualTo(fixedLong.peer().getPreferredSize().width);

            SwingSelect autoShort = new SwingSelect("A").autoWidth(true);
            SwingSelect autoLong = new SwingSelect("A very very long option label")
                    .autoWidth(true);
            assertThat(autoLong.peer().getPreferredSize().width)
                    .isGreaterThan(autoShort.peer().getPreferredSize().width);

            SwingSelect longLabel = new SwingSelect("A").autoWidth(true)
                    .label("A rather long field label").required(true);
            assertThat(longLabel.peer().getPreferredSize().width)
                    .isGreaterThan(autoShort.peer().getPreferredSize().width);
        });
    }

    @Test
    void optionsPruneMissingSelectionsWithoutFiringChange() throws Exception {
        onEdt(() -> {
            List<List<String>> changes = new ArrayList<>();
            SwingSelect select = new SwingSelect("A", "B").value("B").onChange(changes::add);

            select.options("A", "C");
            assertThat(select.optionCount()).isEqualTo(2);
            assertThat(select.selected()).isNull();
            assertThat(changes).isEmpty();

            select.values("A");
            select.clearOptions();
            assertThat(select.optionCount()).isZero();
            assertThat(select.selected()).isNull();
            assertThat(changes).isEmpty();

            select.option("x", "X").option("y", "Y");
            select.multiple(true).values("x", "y");
            assertThat(select.selectedValues()).containsExactly("x", "y");
            select.multiple(false);
            assertThat(select.selectedValues()).containsExactly("x");
            assertThat(changes).isEmpty();
        });
    }

    @Test
    void paintsThemeColorsAndUpdatesAfterThemeSwitch() throws Exception {
        onEdt(() -> {
            SwingSelect outlined = new SwingSelect("Option").label("Label");
            int height = outlined.peer().getPreferredSize().height;
            assertThat(paintPixel(outlined.peer(), 10, height - 6))
                    .isEqualTo(Theme.surface());

            SwingSelect filled = new SwingSelect("Option").label("Label")
                    .variant(SelectVariant.FILLED);
            assertThat(paintPixel(filled.peer(), 5, 5)).isEqualTo(Theme.tableHeader());

            SwingSelect disabled = new SwingSelect("Option").setEnabled(false);
            assertThat(disabled.peer().isEnabled()).isFalse();
            assertThat(disabled.peer().getForeground()).isEqualTo(Theme.mutedText());
            assertThat(disabled.peer().getBackground()).isEqualTo(Theme.surface());

            ThemeManager.setTheme("tokyo-night");
            Theme.refresh(outlined.peer());
            Theme.refresh(filled.peer());
            assertThat(outlined.peer().getBackground())
                    .isEqualTo(TokyoNightTheme.PALETTE.surface());
            assertThat(outlined.peer().getForeground())
                    .isEqualTo(TokyoNightTheme.PALETTE.text());
            assertThat(paintPixel(outlined.peer(), 10, height - 6))
                    .isEqualTo(TokyoNightTheme.PALETTE.surface());
            assertThat(paintPixel(filled.peer(), 5, 5))
                    .isEqualTo(TokyoNightTheme.PALETTE.tableHeader());

            filled.setError("Bad value");
            assertThat(filled.error()).isEqualTo("Bad value");
            assertThat(filled.peer().getToolTipText()).isEqualTo("Bad value");
        });
    }

    @Test
    void popupMatchesAnchorWidthAndExpandsForWideOptions() throws Exception {
        onEdt(() -> {
            SwingSelect select = new SwingSelect("A", "B");
            select.peer().setSize(280, 56);
            select.open(true);
            assertThat(select.popupMenu().getPreferredSize().width).isGreaterThanOrEqualTo(280);
            select.open(false);

            select.options("Very very very very very very very long option label");
            select.peer().setSize(160, 56);
            select.open(true);
            assertThat(select.popupMenu().getPreferredSize().width).isGreaterThan(160);
            select.open(false);

            select.options("X");
            select.peer().setSize(120, 56);
            select.open(true);
            assertThat(select.popupMenu().getPreferredSize().width).isLessThan(200);
            select.open(false);
        });
    }

    @Test
    void popupClosesOnControlResizeMoveAndHideAndDetachesListeners() throws Exception {
        onEdt(() -> {
            SwingSelect select = new SwingSelect("A", "B");
            select.peer().setBounds(10, 10, 200, 56);

            int baseListeners = select.peer().getComponentListeners().length;
            select.open(true);
            assertThat(select.isOpen()).isTrue();
            assertThat(select.peer().getComponentListeners().length).isGreaterThan(baseListeners);

            select.peer().setSize(240, 56);
            for (var listener : select.peer().getComponentListeners()) {
                listener.componentResized(new java.awt.event.ComponentEvent(
                        select.peer(), java.awt.event.ComponentEvent.COMPONENT_RESIZED));
            }
            assertThat(select.isOpen()).isFalse();
            assertThat(select.peer().getComponentListeners().length).isEqualTo(baseListeners);

            select.open(true);
            select.peer().setLocation(30, 30);
            for (var listener : select.peer().getComponentListeners()) {
                listener.componentMoved(new java.awt.event.ComponentEvent(
                        select.peer(), java.awt.event.ComponentEvent.COMPONENT_MOVED));
            }
            assertThat(select.isOpen()).isFalse();

            select.open(true);
            select.peer().setVisible(false);
            for (var listener : select.peer().getComponentListeners()) {
                listener.componentHidden(new java.awt.event.ComponentEvent(
                        select.peer(), java.awt.event.ComponentEvent.COMPONENT_HIDDEN));
            }
            assertThat(select.isOpen()).isFalse();
        });
    }

    @Test
    void outlinedTextIsCenteredAndLongTextDoesNotOverlapArrow() throws Exception {
        onEdt(() -> {
            SwingSelect outlined = new SwingSelect("Option 1").label("Outlined").value("Option 1");
            int width = outlined.peer().getPreferredSize().width;
            int height = outlined.peer().getPreferredSize().height;
            outlined.peer().setSize(width, height);

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics g = image.getGraphics();
            try {
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, width, height);
                outlined.peer().paint(g);
            } finally {
                g.dispose();
            }

            // Compute weighted vertical center of text ink in the value area (x: 16..80, y: 16..height-4)
            int surfaceRgb = Theme.surface().getRGB();
            long sumY = 0;
            long count = 0;
            for (int y = 16; y < height - 4; y++) {
                for (int x = 16; x < Math.min(80, width - 40); x++) {
                    if (image.getRGB(x, y) != surfaceRgb) {
                        sumY += y;
                        count++;
                    }
                }
            }
            assertThat(count).isGreaterThan(0);
            double textCenterY = (double) sumY / count;
            // Content box for OUTLINED with label starts at top=8; visual center is (8 + height) / 2 = 32
            double expectedCenterY = (8.0 + height) / 2.0;
            assertThat(textCenterY).isBetween(expectedCenterY - 2.5, expectedCenterY + 2.5);

            // Long label must be clipped before the chevron area (right gap between text and arrow)
            SwingSelect longVal = new SwingSelect("WWWWWWWWWWWWWWWWWWWWWWWWWWWWWW")
                    .label("Long").value("WWWWWWWWWWWWWWWWWWWWWWWWWWWWWW");
            longVal.peer().setSize(180, height);
            BufferedImage clipped = new BufferedImage(180, height, BufferedImage.TYPE_INT_RGB);
            Graphics g2 = clipped.getGraphics();
            try {
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, 180, height);
                longVal.peer().paint(g2);
            } finally {
                g2.dispose();
            }
            // Gap strip just left of the chevron (pad=14, arrow center=180-14-7=159, left edge~155)
            for (int y = 16; y < height - 4; y++) {
                assertThat(new Color(clipped.getRGB(150, y))).isEqualTo(Theme.surface());
            }
        });
    }

    private static Color paintPixel(Component component, int x, int y) {
        component.setSize(component.getPreferredSize());
        BufferedImage image = new BufferedImage(component.getWidth(), component.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
            component.paint(g);
        } finally {
            g.dispose();
        }
        return new Color(image.getRGB(x, y));
    }

    private static void onEdt(Runnable action) {
        try {
            invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new RuntimeException(cause);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }
}
