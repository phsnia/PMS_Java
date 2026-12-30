package com.example.pms_java.Presentation.Components.Icon;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.TokyoNightTheme;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SvgIconTest {

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(ThemeManager::reset);
    }

    @Test
    void materialIconHasDefaultMediumSize() throws Exception {
        onEdt(() -> {
            SvgIcon icon = MaterialIcon.ADD.create();

            assertThat(icon.getIconWidth()).isEqualTo(24);
            assertThat(icon.getIconHeight()).isEqualTo(24);
            assertThat(icon.getPreferredSize().width).isEqualTo(24);
            assertThat(icon.getPreferredSize().height).isEqualTo(24);
            assertThat(icon.color()).isEqualTo(IconColor.INHERIT);
            assertThat(icon.htmlColor()).isNull();
        });
    }

    @Test
    void fontSizeSupportsPresetsAndCustomPixels() throws Exception {
        onEdt(() -> {
            SvgIcon icon = MaterialIcon.HOME.create();

            icon.fontSize(IconSize.SMALL);
            assertThat(icon.getIconWidth()).isEqualTo(20);
            icon.fontSize(IconSize.LARGE);
            assertThat(icon.getIconHeight()).isEqualTo(35);
            icon.fontSize(40);
            assertThat(icon.fontSize()).isEqualTo(40);
            assertThat(icon.getPreferredSize().width).isEqualTo(40);

            assertThatThrownBy(() -> icon.fontSize(0))
                    .isInstanceOf(IllegalArgumentException.class);
        });
    }

    @Test
    void paintsHtmlColorAtCenter() throws Exception {
        onEdt(() -> {
            SvgIcon icon = MaterialIcon.ADD.create().htmlColor(Color.RED);
            assertThat(pixel(icon, 12, 12)).isEqualTo(Color.RED);
            assertThat(pixel(icon, 1, 1)).isNotEqualTo(Color.RED);
        });
    }

    @Test
    void paletteColorsFollowActiveTheme() throws Exception {
        onEdt(() -> {
            SvgIcon primary = MaterialIcon.ADD.create().color(IconColor.PRIMARY);
            SvgIcon error = MaterialIcon.ADD.create().color(IconColor.ERROR);
            assertThat(pixel(primary, 12, 12)).isEqualTo(Theme.accent());
            assertThat(pixel(error, 12, 12)).isEqualTo(Theme.danger());

            ThemeManager.setTheme("tokyo-night");
            assertThat(pixel(primary, 12, 12))
                    .isEqualTo(TokyoNightTheme.PALETTE.accent());
            assertThat(pixel(error, 12, 12))
                    .isEqualTo(TokyoNightTheme.PALETTE.danger());
        });
    }

    @Test
    void inheritColorUsesOwnerForeground() throws Exception {
        onEdt(() -> {
            SvgIcon icon = MaterialIcon.ADD.create().htmlColor(null);
            icon.setForeground(Color.BLUE);
            assertThat(pixel(icon, 12, 12)).isEqualTo(Color.BLUE);

            SvgIcon custom = MaterialIcon.ADD.create().color(IconColor.ACTION);
            assertThat(pixel(custom, 12, 12)).isEqualTo(Theme.text());
        });
    }

    @Test
    void titleAccessBecomesAccessibleNameAndTooltip() throws Exception {
        onEdt(() -> {
            SvgIcon icon = MaterialIcon.DELETE.create();
            assertThat(icon.getToolTipText()).isNull();

            icon.titleAccess("Delete item");
            assertThat(icon.titleAccess()).isEqualTo("Delete item");
            assertThat(icon.getToolTipText()).isEqualTo("Delete item");
            assertThat(icon.getAccessibleContext().getAccessibleName()).isEqualTo("Delete item");

            icon.titleAccess(null);
            assertThat(icon.titleAccess()).isEmpty();
            assertThat(icon.getToolTipText()).isNull();
            assertThat(icon.getAccessibleContext().getAccessibleName()).isEmpty();
        });
    }

    @Test
    void parsesAllSupportedPathCommandsIncludingArcs() {
        Path2D.Double lines = SvgPath.parse("M0 0 L24 24");
        Rectangle2D lineBounds = lines.getBounds2D();
        assertThat(lineBounds.getWidth()).isEqualTo(24);
        assertThat(lineBounds.getHeight()).isEqualTo(24);

        Path2D.Double curves = SvgPath.parse(
                "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2z");
        Rectangle2D curveBounds = curves.getBounds2D();
        assertThat(curveBounds.getMinX()).isCloseTo(2, org.assertj.core.data.Offset.offset(0.5));
        assertThat(curveBounds.getMaxX()).isCloseTo(22, org.assertj.core.data.Offset.offset(0.5));
        assertThat(curveBounds.getMinY()).isCloseTo(2, org.assertj.core.data.Offset.offset(0.5));
        assertThat(curveBounds.getMaxY()).isCloseTo(22, org.assertj.core.data.Offset.offset(0.5));

        Path2D.Double mixed = SvgPath.parse(
                "M4.5 12a7.5 7.5 0 0015 0m-15 0a7.5 7.5 0 1115 0H21q1 2 0 4t-2 0z");
        assertThat(mixed.getBounds2D().getWidth()).isGreaterThan(10);
    }

    @Test
    void allCatalogIconsParseToNonEmptyPaths() {
        for (MaterialIcon icon : MaterialIcon.values()) {
            Path2D.Double path = SvgPath.parse(icon.path());
            assertThat(path.getBounds2D().isEmpty())
                    .as("icon %s should draw something", icon)
                    .isFalse();
        }
    }

    private static Color pixel(SvgIcon icon, int x, int y) {
        int size = Math.max(icon.getIconWidth(), icon.getIconHeight());
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, size, size);
            icon.paintIcon(icon, g, 0, 0);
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
