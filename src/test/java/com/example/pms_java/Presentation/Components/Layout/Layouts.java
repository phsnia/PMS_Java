package com.example.pms_java.Presentation.Components.Layout;

import com.example.pms_java.Presentation.Components.Feedback.Alert.SwingAlert;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Helpers shared by the layout tests.
 */
final class Layouts {

    private Layouts() {
    }

    /**
     * Panel that can be stretched and can shrink to nothing.
     */
    static JPanel block(int width, int height) {
        JPanel block = new JPanel(null);
        block.setPreferredSize(new Dimension(width, height));
        block.setMinimumSize(new Dimension());
        return block;
    }

    /**
     * Panel that keeps its size, like a button.
     */
    static JPanel fixed(int width, int height) {
        JPanel fixed = block(width, height);
        fixed.setMinimumSize(fixed.getPreferredSize());
        fixed.setMaximumSize(fixed.getPreferredSize());
        return fixed;
    }

    static JComponent longAlert() {
        return new SwingAlert("The order was saved, but the printer did not answer. ".repeat(6)).peer();
    }

    /**
     * Lays out a component and everything in it, without a window.
     */
    static void layOut(Component component, int width, int height) {
        component.setSize(width, height);
        layOutChildren(component);
    }

    /**
     * Gives a component the height it asks for at a width.
     */
    static void layOutAtWidth(Component component, int width) {
        component.setSize(width, component.getHeight());
        layOut(component, width, component.getPreferredSize().height);
    }

    private static void layOutChildren(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layOutChildren(child);
            }
        }
    }

    static BufferedImage paint(Component component) {
        BufferedImage image = new BufferedImage(component.getWidth(), component.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        component.paint(image.createGraphics());
        return image;
    }
}
