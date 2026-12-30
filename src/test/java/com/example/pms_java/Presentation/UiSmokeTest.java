package com.example.pms_java.Presentation;

import com.example.pms_java.Presentation.Components.Animation.SwingTransition;
import com.example.pms_java.Presentation.Components.Animation.TransitionType;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.DataGrid.SwingDataGrid;
import com.example.pms_java.Presentation.Components.Feedback.Alert.AlertSeverity;
import com.example.pms_java.Presentation.Components.Feedback.Skeleton.SkeletonVariant;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Screens.LoginScreen;
import com.example.pms_java.Presentation.Screens.MainScreen;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class UiSmokeTest {

    @Test
    void factoriesCreateEveryComponentHeadlessly() {
        onEdt(() -> {
            UI ui = new UI();

            assertThat(ui.textfield().text()).isEmpty();
            assertThat(ui.textfield("Hello").text()).isEqualTo("Hello");
            assertThat(ui.textfield().password(true).isPassword()).isTrue();
            assertThat(ui.button("Save").text()).isEqualTo("Save");
            assertThat(ui.button().text()).isEmpty();
            assertThat(ui.checkbox("Accept").label()).isEqualTo("Accept");
            assertThat(ui.checkbox().checked()).isFalse();
            assertThat(ui.select("A", "B").optionCount()).isEqualTo(2);
            assertThat(ui.select().isMultiple()).isFalse();
            assertThat(ui.switchInput().checked()).isFalse();
            assertThat(ui.switchInput("Wi-Fi").label()).isEqualTo("Wi-Fi");
            assertThat(ui.slider().max()).isEqualTo(100);
            assertThat(ui.slider(10, 20).value()).isEqualTo(10);
            assertThat(ui.alert("Saved").message()).isEqualTo("Saved");
            assertThat(ui.alert(AlertSeverity.ERROR, "Failed").severity()).isEqualTo(AlertSeverity.ERROR);
            assertThat(ui.skeleton().variant()).isEqualTo(SkeletonVariant.TEXT);
            assertThat(ui.skeleton(SkeletonVariant.CIRCULAR).variant()).isEqualTo(SkeletonVariant.CIRCULAR);
            assertThat(ui.circularProgress().value()).isZero();
            assertThat(ui.linearProgress().max()).isEqualTo(100);
            assertThat(ui.dialog(new JPanel()).isOpen()).isFalse();
            assertThat(ui.stack().gap()).isZero();
            assertThat(ui.row().add(new JPanel(), new JPanel()).peer().getComponentCount()).isEqualTo(2);
            assertThat(ui.grid().columns()).isEqualTo(12);
            assertThat(ui.box(new JPanel()).content()).isNotNull();
            assertThat(ui.container(new JPanel()).gutters()).isTrue();
            assertThat(ui.icon(MaterialIcon.HOME).getIconWidth()).isEqualTo(24);
            assertThat(ui.icon("M0 0h24v24H0z").getIconHeight()).isEqualTo(24);
            assertThat(ui.themeSelector().peer()).isNotNull();
            assertThat(ui.<String>crud()).isNotNull();
            assertThat(ui.sidebar().peer()).isNotNull();
            assertThat(ui.fileDropZone().peer()).isNotNull();
            assertThat(ui.fileImportExport().peer()).isNotNull();
            assertThat(ui.dashboard().peer()).isNotNull();

            assertThat(ui.pagination(10).count()).isEqualTo(10);

            SwingDataGrid<Object> table = ui.dataGrid();
            assertThat(table.rowCount()).isZero();
        });
    }

    @Test
    void transitionFactoriesWrapTheirTarget() {
        onEdt(() -> {
            UI ui = new UI();
            List<Function<JPanel, SwingTransition>> factories = List.of(ui::fade, ui::grow,
                    ui::slide, ui::zoom, ui::collapse,
                    target -> ui.transition(TransitionType.FADE, target));
            for (Function<JPanel, SwingTransition> factory : factories) {
                JPanel target = new JPanel();
                SwingTransition transition = factory.apply(target);
                assertThat(transition.peer().getComponents()).containsExactly(target);
                assertThat(transition.isShown()).isFalse();
            }
            assertThatNullPointerException().isThrownBy(() -> ui.fade(null));
            assertThatNullPointerException().isThrownBy(() -> ui.transition(null, new JPanel()));
        });
    }

    @Test
    void animationDemoPagePaintsAndItsButtonsAnimate() {
        onEdt(() -> {
            JPanel page = SwingDemo.animationDemo(new UI());
            page.setSize(800, 600);
            layout(page);
            page.paint(new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB).createGraphics());

            List<JButton> buttons = new ArrayList<>();
            collectButtons(page, buttons);
            assertThat(buttons).extracting(JButton::getText).contains(
                    "Hide Fade", "Hide Grow", "Hide Slide", "Hide Zoom", "Hide Collapse");
            buttons.forEach(JButton::doClick);
        });
    }

    private static void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) {
                layout(nested);
            }
        }
    }

    private static void collectButtons(Container container, List<JButton> found) {
        for (Component child : container.getComponents()) {
            if (child instanceof JButton button && button.getText() != null
                    && !button.getText().isEmpty()) {
                found.add(button);
            } else if (child instanceof Container nested) {
                collectButtons(nested, found);
            }
        }
    }

    @Test
    void mainScreenNavigationAddsOneSidebarItemPerScreen() {
        onEdt(() -> {
            UI ui = new UI();
            MainScreen main = new MainScreen(ui);
            main.add("First", new JPanel());
            main.add("Second", new JPanel());

            assertThat(main.sidebar().size()).isEqualTo(2);
            assertThat(main.sidebar().activeIndex()).isZero();
        });
    }

    @Test
    void loginScreenIsConstructibleWithoutADisplay() {
        onEdt(() -> {
            LoginScreen screen = new LoginScreen(new UI());
            assertThat(screen.getComponentCount()).isEqualTo(1);
        });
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
