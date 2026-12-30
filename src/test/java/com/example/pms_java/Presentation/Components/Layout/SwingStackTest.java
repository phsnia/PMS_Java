package com.example.pms_java.Presentation.Components.Layout;

import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Checkbox.SwingCheckbox;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.ThemePalette;
import com.example.pms_java.Presentation.Components.Core.ThemeRegistry;
import com.example.pms_java.Presentation.Components.Select.SwingSelect;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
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

class SwingStackTest {

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(ThemeManager::reset);
    }

    @Test
    void placesChildrenInOrderWithGaps() throws Exception {
        invokeAndWait(() -> {
            JPanel[] children = {block(50, 30), block(80, 30), block(60, 30)};
            SwingStack column = SwingStack.column().gap(8).add(children);
            assertThat(column.peer().getPreferredSize()).isEqualTo(new Dimension(80, 106));
            layOut(column.peer(), 400, 300);
            assertThat(children).extracting(JPanel::getY).containsExactly(0, 38, 76);
            assertThat(children).extracting(JPanel::getWidth).containsOnly(400);
            assertThat(children).extracting(JPanel::getHeight).containsOnly(30);

            SwingStack row = SwingStack.row().gap(8).add(children);
            assertThat(row.peer().getPreferredSize()).isEqualTo(new Dimension(206, 30));
            layOut(row.peer(), 400, 40);
            assertThat(children).extracting(JPanel::getX).containsExactly(0, 58, 146);
            assertThat(children).extracting(JPanel::getHeight).containsOnly(40);
        });
    }

    @Test
    void rejectsInvalidOptionsAndKeepsTheOldOnes() throws Exception {
        invokeAndWait(() -> {
            SwingStack stack = SwingStack.column().gap(5);
            assertThatIllegalArgumentException().isThrownBy(() -> stack.gap(-1));
            assertThatNullPointerException().isThrownBy(() -> stack.align(null));
            assertThatNullPointerException().isThrownBy(() -> stack.justify(null));
            assertThatNullPointerException().isThrownBy(() -> stack.grow(null));
            assertThat(stack.gap()).isEqualTo(5);
            assertThat(stack.align()).isEqualTo(Align.STRETCH);
            assertThat(stack.justify()).isEqualTo(Justify.START);
        });
    }

    @Test
    void hiddenAndRemovedChildrenTakeNoSpace() throws Exception {
        invokeAndWait(() -> {
            JPanel first = block(50, 30);
            JPanel second = block(50, 30);
            JPanel third = block(50, 30);
            SwingStack stack = SwingStack.column().gap(8).add(first, second, third);
            second.setVisible(false);
            layOut(stack.peer(), 100, 300);
            assertThat(third.getY()).isEqualTo(38);
            assertThat(stack.peer().getPreferredSize().height).isEqualTo(68);

            second.setVisible(true);
            layOut(stack.peer(), 100, 300);
            assertThat(third.getY()).isEqualTo(76);

            stack.peer().remove(first);
            layOut(stack.peer(), 100, 300);
            assertThat(third.getY()).isEqualTo(38);
        });
    }

    @Test
    void alignsAcrossAndStretchesOnlyUpToTheMaximumSize() throws Exception {
        invokeAndWait(() -> {
            JComponent button = new SwingButton("Save").peer();
            int natural = button.getPreferredSize().width;
            JPanel panel = block(50, 30);
            SwingStack column = SwingStack.column().add(button, panel);
            layOut(column.peer(), 400, 300);
            assertThat(button.getBounds()).isEqualTo(new Rectangle(0, 0, natural, button.getPreferredSize().height));
            assertThat(panel.getWidth()).isEqualTo(400);

            layOut(column.align(Align.CENTER).peer(), 400, 300);
            assertThat(panel.getBounds()).isEqualTo(new Rectangle(175, 36, 50, 30));
            layOut(column.align(Align.END).peer(), 400, 300);
            assertThat(panel.getX()).isEqualTo(350);
            layOut(column.align(Align.START).peer(), 400, 300);
            assertThat(panel.getX()).isZero();

            SwingStack row = SwingStack.row().align(Align.CENTER).add(panel);
            layOut(row.peer(), 400, 100);
            assertThat(panel.getBounds()).isEqualTo(new Rectangle(0, 35, 50, 30));

            JComponent field = new SwingTextField().fullWidth(true).peer();
            layOut(SwingStack.column().add(field).peer(), 700, 300);
            assertThat(field.getWidth()).isEqualTo(700);
        });
    }

    @Test
    void growingChildrenShareTheRemainingSpace() throws Exception {
        invokeAndWait(() -> {
            JPanel title = fixed(80, 30);
            JPanel table = block(200, 100);
            layOut(SwingStack.column().gap(10).add(title).grow(table).peer(), 300, 500);
            assertThat(table.getBounds()).isEqualTo(new Rectangle(0, 40, 300, 460));

            JPanel left = fixed(50, 30);
            JPanel right = block(50, 30);
            layOut(SwingStack.row().grow(left).grow(right).peer(), 301, 30);
            assertThat(left.getWidth()).as("grows past its maximum size").isEqualTo(150);
            assertThat(right.getX() + right.getWidth()).as("no pixel is lost").isEqualTo(301);
        });
    }

    @Test
    void remainingSpaceGoesWhereJustifySays() throws Exception {
        invokeAndWait(() -> {
            JPanel first = fixed(50, 30);
            JPanel second = fixed(70, 30);
            SwingStack row = SwingStack.row().gap(10).add(first, second);
            layOut(row.peer(), 330, 30);
            assertThat(List.of(first.getX(), second.getX())).containsExactly(0, 60);
            layOut(row.justify(Justify.END).peer(), 330, 30);
            assertThat(List.of(first.getX(), second.getX())).containsExactly(200, 260);
            layOut(row.justify(Justify.CENTER).peer(), 330, 30);
            assertThat(List.of(first.getX(), second.getX())).containsExactly(100, 160);
            layOut(row.justify(Justify.SPACE_BETWEEN).peer(), 330, 30);
            assertThat(List.of(first.getX(), second.getX())).containsExactly(0, 260);

            layOut(row.justify(Justify.END).peer(), 100, 30);
            assertThat(first.getX()).as("the start stays visible when nothing fits").isZero();
        });
    }

    @Test
    void shrinksInProportionButNotBelowTheMinimum() throws Exception {
        invokeAndWait(() -> {
            JPanel stiff = fixed(100, 30);
            JPanel soft = block(200, 30);
            JPanel softer = block(100, 30);
            SwingStack row = SwingStack.row().gap(10).add(stiff, soft, softer);
            layOut(row.peer(), 270, 30);
            assertThat(List.of(stiff.getWidth(), soft.getWidth(), softer.getWidth())).containsExactly(100, 100, 50);
            layOut(row.peer(), 60, 30);
            assertThat(List.of(stiff.getWidth(), soft.getWidth(), softer.getWidth())).containsExactly(100, 0, 0);
        });
    }

    @Test
    void kitComponentsShrinkAgainAfterGrowingAndAreNeverSquashed() throws Exception {
        invokeAndWait(() -> {
            JComponent field = new SwingTextField().peer();
            JComponent button = new SwingButton("Search").peer();
            SwingStack row = SwingStack.row().grow(field).add(button);
            layOut(row.peer(), 900, 60);
            layOut(row.peer(), 250, 60);
            assertThat(button.getWidth()).isEqualTo(button.getPreferredSize().width);
            assertThat(field.getWidth()).isEqualTo(250 - button.getWidth());

            for (JComponent control : List.of(field, button, new SwingSelect("A").peer(),
                    new SwingCheckbox("Check").peer())) {
                layOut(SwingStack.column().add(control).peer(), 400, 5);
                assertThat(control.getHeight()).isEqualTo(control.getPreferredSize().height);
            }
        });
    }

    @Test
    void wrappedTextPushesTheNextChildDown() throws Exception {
        invokeAndWait(() -> {
            JComponent alert = longAlert();
            JPanel below = fixed(50, 30);
            JComponent inner = SwingStack.column().add(alert).peer();
            JComponent stack = SwingStack.column().gap(8).add(inner, below).peer();
            layOutAtWidth(stack, 900);
            int wide = alert.getHeight();
            layOutAtWidth(stack, 300);
            assertThat(alert.getHeight()).isGreaterThan(wide).isEqualTo(alert.getPreferredSize().height);
            assertThat(below.getY()).isEqualTo(alert.getHeight() + 8);
            assertThat(below.getY() + below.getHeight()).isEqualTo(stack.getHeight());
            layOutAtWidth(stack, 900);
            assertThat(alert.getHeight()).isEqualTo(wide);

            JComponent beside = longAlert();
            JComponent row = SwingStack.row().add(fixed(100, 20)).grow(beside).peer();
            layOutAtWidth(row, 400);
            assertThat(beside.getWidth()).isEqualTo(300);
            assertThat(row.getHeight()).isEqualTo(beside.getPreferredSize().height);
        });
    }

    @Test
    void dividersAreDrawnBetweenVisibleChildrenInTheThemeColor() throws Exception {
        invokeAndWait(() -> {
            JPanel hidden = fixed(20, 10);
            hidden.setVisible(false);
            JPanel[] children = {fixed(20, 10), hidden, fixed(20, 10), fixed(20, 10)};
            for (JPanel child : children) {
                child.setOpaque(false);
            }
            SwingStack stack = SwingStack.column().gap(9).dividers(true).add(children);
            layOutAtWidth(stack.peer(), 40);
            for (ThemePalette theme : ThemeRegistry.all()) {
                ThemeManager.setTheme(theme.id());
                BufferedImage image = paint(stack.peer());
                for (int y = 0; y < image.getHeight(); y++) {
                    assertThat(image.getRGB(39, y)).as("row %d", y)
                            .isEqualTo(y == 14 || y == 33 ? Theme.border().getRGB() : 0);
                }
            }

            JPanel opaque = block(20, 10);
            SwingStack noGap = SwingStack.row().dividers(true).add(block(20, 10), opaque);
            layOutAtWidth(noGap.peer(), 41);
            assertThat(opaque.getX()).as("room for the line").isEqualTo(21);
            assertThat(paint(noGap.peer()).getRGB(20, 5)).isEqualTo(Theme.border().getRGB());
        });
    }

    @Test
    void respectsABorderOnThePeer() throws Exception {
        invokeAndWait(() -> {
            JPanel child = block(50, 30);
            JPanel peer = SwingStack.column().add(child).peer();
            peer.setBorder(BorderFactory.createEmptyBorder(1, 2, 3, 4));
            assertThat(peer.getPreferredSize()).isEqualTo(new Dimension(56, 34));
            layOut(peer, 100, 100);
            assertThat(child.getBounds()).isEqualTo(new Rectangle(2, 1, 94, 30));
        });
    }
}
