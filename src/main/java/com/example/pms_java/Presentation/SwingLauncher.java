package com.example.pms_java.Presentation;

import com.example.pms_java.Applications.Sandbox.OrderModule.OrderService;
import com.example.pms_java.PmsJavaApplication;
import com.example.pms_java.Presentation.Components.Core.SwingApp;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Screens.LoginScreen;
import com.example.pms_java.Presentation.Screens.MainScreen;
import com.example.pms_java.Presentation.Screens.Order.OrderListScreen;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * @brief Desktop entry point: boots the Spring context in the same JVM, then shows the Swing UI.
 */
public final class SwingLauncher {

    private SwingLauncher() {
    }

    /**
     * @brief Starts Spring without a web server, then opens the main window.
     * A startup failure is shown in a dialog instead of the window.
     * @param args passed on to Spring
     */
    public static void main(String[] args) {
        Theme.install();

        ConfigurableApplicationContext context;
        try {
            context = new SpringApplicationBuilder(PmsJavaApplication.class)
                    .web(WebApplicationType.NONE)
                    .headless(false)
                    .run(args);
        } catch (Exception ex) {
            ex.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Could not start the application context:\n" + rootMessage(ex)
                            + "\n\nCheck your database settings (.env) and try again.",
                    "PMS", JOptionPane.ERROR_MESSAGE));
            return;
        }

        OrderService orderService = context.getBean(OrderService.class);
        Runtime.getRuntime().addShutdownHook(new Thread(context::close));

        SwingUtilities.invokeLater(() -> {
            UI ui = new UI();
            SwingApp app = ui.app("PMS");
            app.addHeaderAction(ui.themeSelector().peer());
//            LoginScreen login = new LoginScreen(ui);
//            login.onSubmit(credentials -> {
//                MainScreen main = new MainScreen(ui);
//                main.add("Orders", new OrderListScreen(ui, app.frame(), orderService));
//                app.title("PMS - Order Manager");
//                app.setContent(main);
//                app.setStatus("Signed in");
//            });
//            app.setContent(login);
//            app.setStatus("Not signed in");
            MainScreen main = new MainScreen(ui);
            main.add("Orders", new OrderListScreen(ui, app.frame(), orderService));
            app.title("PMS - Order Manager");
            app.setContent(main);
            app.setStatus("Signed in");
            app.show();
        });
    }

    private static String rootMessage(Throwable ex) {
        Throwable current = ex;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current.getMessage() == null ? current.getClass().getSimpleName() : current.getMessage();
    }
}
