package com.example.pms_java.Presentation.Components.Layout;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.ThemePalette;
import com.example.pms_java.Presentation.Components.Core.ThemeRegistry;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import javax.swing.JPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static com.example.pms_java.Presentation.Components.Layout.Layouts.block;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.fixed;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.layOut;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.layOutAtWidth;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.longAlert;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.paint;
import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class SwingBoxTest {

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(ThemeManager::reset);
    }

    @Test
    void keepsPaddingAroundTheContent() throws Exception {
        invokeAndWait(() -> {
            JPanel content = block(100, 40);
            SwingBox box = new SwingBox(content).padding(16);
            assertThat(box.peer().getPreferredSize()).isEqualTo(new Dimension(132, 72));
            layOut(box.peer(), 232, 172);
            assertThat(content.getBounds()).isEqualTo(new Rectangle(16, 16, 200, 140));

            box.padding(5, 10);
            assertThat(box.peer().getPreferredSize()).isEqualTo(new Dimension(120, 50));

            JPanel other = block(10, 10);
            box.content(other);
            assertThat(box.peer().getComponents()).containsExactly(other);
            assertThat(box.content()).isSameAs(other);
            assertThat(box.content(null).peer().getPreferredSize()).isEqualTo(new Dimension(20, 10));
        });
    }

    @Test
    void rejectsInvalidOptions() throws Exception {
        invokeAndWait(() -> {
            SwingBox box = new SwingBox(block(10, 10)).padding(2);
            assertThatIllegalArgumentException().isThrownBy(() -> box.padding(-1));
            assertThatIllegalArgumentException().isThrownBy(() -> box.padding(1, -1));
            assertThatIllegalArgumentException().isThrownBy(() -> box.rounded(-1));
            assertThatNullPointerException().isThrownBy(() -> box.color(null));
            assertThat(box.peer().getPreferredSize()).isEqualTo(new Dimension(14, 14));
        });
    }

    @Test
    void colorsFollowTheThemeAndCornersStayTransparent() throws Exception {
        invokeAndWait(() -> {
            SwingBox box = new SwingBox(null).border(true).rounded(8);
            box.peer().setSize(60, 60);
            for (ThemePalette theme : ThemeRegistry.all()) {
                ThemeManager.setTheme(theme.id());
                assertThat(paint(box.color(BoxColor.TRANSPARENT).peer()).getRGB(30, 30)).isZero();
                assertThat(paint(box.color(BoxColor.BACKGROUND).peer()).getRGB(30, 30))
                        .isEqualTo(Theme.background().getRGB());
                BufferedImage image = paint(box.color(BoxColor.SURFACE).peer());
                assertThat(image.getRGB(30, 30)).isEqualTo(Theme.surface().getRGB());
                assertThat(image.getRGB(30, 0)).isEqualTo(Theme.border().getRGB());
                assertThat(image.getRGB(59, 30)).isEqualTo(Theme.border().getRGB());
                assertThat(image.getRGB(0, 0)).isZero();
                assertThat(image.getRGB(59, 59)).isZero();
            }
        });
    }

    @Test
    void contentDoesNotCoverTheBorder() throws Exception {
        invokeAndWait(() -> {
            JPanel content = block(10, 10);
            JPanel peer = new SwingBox(content).border(true).peer();
            layOut(peer, 12, 12);
            assertThat(content.getLocation()).isEqualTo(new Point(1, 1));
            assertThat(paint(peer).getRGB(0, 6)).isEqualTo(Theme.border().getRGB());
            assertThat(paint(peer).getRGB(11, 6)).isEqualTo(Theme.border().getRGB());
        });
    }

    @Test
    void passesOnTheSizeLimitsAndWrapsText() throws Exception {
        invokeAndWait(() -> {
            JPanel peer = new SwingBox(fixed(50, 20)).padding(5).peer();
            assertThat(peer.getMaximumSize()).isEqualTo(new Dimension(60, 30));
            assertThat(peer.getMinimumSize()).isEqualTo(new Dimension(60, 30));

            JComponent alert = longAlert();
            JComponent stack = SwingStack.column().add(new SwingBox(alert).padding(10).peer()).peer();
            layOutAtWidth(stack, 800);
            int wide = alert.getHeight();
            layOutAtWidth(stack, 300);
            assertThat(alert.getHeight()).isGreaterThan(wide).isEqualTo(alert.getPreferredSize().height);
            assertThat(stack.getHeight()).isEqualTo(alert.getHeight() + 20);
        });
    }
}
