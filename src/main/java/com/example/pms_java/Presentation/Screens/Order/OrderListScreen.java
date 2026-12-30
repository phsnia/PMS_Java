package com.example.pms_java.Presentation.Screens.Order;

import com.example.pms_java.Applications.Sandbox.OrderModule.Order;
import com.example.pms_java.Applications.Sandbox.OrderModule.OrderService;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.DataGrid.Column;
import com.example.pms_java.Presentation.Components.DataGrid.SwingDataGrid;
import com.example.pms_java.Presentation.Components.DropMenu.SwingDropMenu;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

/**
 * @brief Order list with search, sorting, paging and CRUD backed by `OrderService`.
 */
public final class OrderListScreen extends JPanel {
    private final UI ui;
    private final Window owner;
    private final OrderService service;
    private final SwingDataGrid<Order> table;
    private final JLabel status = new JLabel(" ");

    /**
     * @brief Creates the screen and starts loading the orders.
     * @param ui component factory
     * @param owner window that owns the form dialogs
     * @param service order persistence, called off the EDT
     */
    public OrderListScreen(UI ui, Window owner, OrderService service) {
        super(new BorderLayout(0, Theme.GAP));
        this.ui = ui;
        this.owner = owner;
        this.service = service;
        setOpaque(false);

        table = ui.dataGrid();
        table.addColumn(Column.<Order, String>of("ID", String.class, order -> order.getId().toString()).width(280))
                .addColumn(Column.<Order, String>of("Customer", String.class, order -> order.getCustomerId().toString()).width(280))
                .addColumn(Column.<Order, BigDecimal>of("Total", BigDecimal.class, Order::getTotal).width(100))
                .addColumn(Column.<Order, String>of("Status", String.class, Order::getStatus).width(100))
                .addColumn(Column.<Order, String>of("Created", String.class, order -> order.getCreatedAt().toString()).width(180));
        table.pageSize(10);
        table.setCrudEnabled(true);
        table.onRowDoubleClick(this::editRow);
        table.setCreateHandler(this::createRow);
        table.setEditHandler(this::editRow);
        table.setDeleteHandler(this::deleteRow);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Orders");
        title.setFont(Theme.TITLE_FONT);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(refresh);
        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        status.setForeground(Theme.mutedText());

        add(header, BorderLayout.NORTH);
        add(table.peer(), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        refresh();
    }

    /**
     * @brief Reloads the orders in the background and shows the result in the status line.
     */
    public void refresh() {
        setBusy("Loading orders...");
        table.loading(true);
        new SwingWorker<List<Order>, Void>() {
            @Override
            protected List<Order> doInBackground() {
                return service.list();
            }

            @Override
            protected void done() {
                table.loading(false);
                try {
                    List<Order> rows = get();
                    table.rows(rows);
                    setBusy(rows.size() + " orders loaded");
                } catch (Exception ex) {
                    fail("Could not load orders", ex);
                }
            }
        }.execute();
    }

    private Optional<Order> createRow() {
        SwingTextField customerBox = ui.textfield().label("Customer ID")
                .placeholder("Customer UUID");
        SwingTextField totalBox = ui.textfield().label("Total").placeholder("Total");
        SwingDropMenu statusBox = ui.dropMenu("pending", "paid", "cancelled").setPlaceholder("Status");

        ui.<Order>form(owner, "New order")
                .addText(customerBox)
                .addText(totalBox)
                .addDrop("Status", statusBox)
                .validate(() -> {
                    try {
                        UUID.fromString(customerBox.text().trim());
                    } catch (IllegalArgumentException ex) {
                        return "Customer ID must be a UUID.";
                    }
                    try {
                        if (new BigDecimal(totalBox.text().trim()).signum() < 0) {
                            return "Total must be >= 0.";
                        }
                    } catch (NumberFormatException ex) {
                        return "Total must be a number.";
                    }
                    return null;
                })
                .result(() -> {
                    UUID customerId = UUID.fromString(customerBox.text().trim());
                    BigDecimal total = new BigDecimal(totalBox.text().trim());
                    String state = statusBox.selected() == null ? "pending" : statusBox.selected();
                    return Optional.of(new Order(customerId, total, state));
                })
                .show()
                .ifPresent(order -> persistCreate(order.getCustomerId(), order.getTotal(), order.getStatus()));
        return Optional.empty();
    }

    private Optional<Order> editRow(Order existing) {
        SwingDropMenu statusBox = ui.dropMenu("pending", "paid", "cancelled")
                .setPlaceholder("Status")
                .select(statusIndex(existing.getStatus()));

        ui.<String>form(owner, "Update order status")
                .addText(ui.textfield(existing.getCustomerId().toString()).label("Customer ID")
                        .setEnabled(false))
                .addText(ui.textfield(existing.getTotal().toPlainString()).label("Total")
                        .setEnabled(false))
                .addDrop("Status", statusBox)
                .result(() -> Optional.of(
                        statusBox.selected() == null ? existing.getStatus() : statusBox.selected()))
                .show()
                .ifPresent(state -> persistUpdate(existing.getId(), state));
        return Optional.empty();
    }

    private void deleteRow(Order existing) {
        setBusy("Deleting order...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                service.delete(existing.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    setBusy("Deleted order");
                    refresh();
                } catch (Exception ex) {
                    fail("Could not delete order", ex);
                    refresh();
                }
            }
        }.execute();
    }

    private void persistCreate(UUID customerId, BigDecimal total, String state) {
        setBusy("Saving new order...");
        new SwingWorker<Order, Void>() {
            @Override
            protected Order doInBackground() {
                return service.create(customerId, total, state);
            }

            @Override
            protected void done() {
                try {
                    Order created = get();
                    setBusy("Created order " + created.getId());
                    refresh();
                } catch (Exception ex) {
                    fail("Could not create order", ex);
                }
            }
        }.execute();
    }

    private void persistUpdate(UUID id, String state) {
        setBusy("Saving changes...");
        new SwingWorker<Order, Void>() {
            @Override
            protected Order doInBackground() {
                return service.updateStatus(id, state);
            }

            @Override
            protected void done() {
                try {
                    Order updated = get();
                    setBusy("Updated order " + updated.getId());
                    refresh();
                } catch (Exception ex) {
                    fail("Could not update order", ex);
                }
            }
        }.execute();
    }

    private void setBusy(String message) {
        status.setText(message);
    }

    private void fail(String action, Exception ex) {
        Throwable cause = unwrap(ex);
        String message = cause.getMessage() == null || cause.getMessage().isBlank()
                ? cause.getClass().getSimpleName()
                : cause.getMessage();
        setBusy(action + ": " + message);
        JOptionPane.showMessageDialog(this, message, action, JOptionPane.ERROR_MESSAGE);
    }

    private static Throwable unwrap(Throwable ex) {
        if (ex instanceof ExecutionException || ex instanceof CompletionException) {
            return ex.getCause() == null ? ex : unwrap(ex.getCause());
        }
        return ex;
    }

    private static int statusIndex(String value) {
        if (value == null) {
            return -1;
        }
        return switch (value) {
            case "pending" -> 0;
            case "paid" -> 1;
            case "cancelled" -> 2;
            default -> -1;
        };
    }
}
