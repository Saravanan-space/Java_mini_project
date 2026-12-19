package com.parking.ui;

import com.parking.exception.InvalidVehicleException;
import com.parking.exception.ParkingException;
import com.parking.exception.SlotUnavailableException;
import com.parking.exception.TicketNotFoundException;
import com.parking.model.Car;
import com.parking.model.ElectricVehicle;
import com.parking.model.ParkingSlot;
import com.parking.model.ParkingTicket;
import com.parking.model.Receipt;
import com.parking.model.SlotStatus;
import com.parking.model.TwoWheeler;
import com.parking.model.Vehicle;
import com.parking.model.VehicleType;
import com.parking.service.OccupancyStats;
import com.parking.service.ParkingLotController;
import com.parking.tariff.StandardTariffStrategy;
import com.parking.tariff.TariffStrategy;
import com.parking.tariff.WeekendTariffStrategy;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Main Swing desktop dashboard for the SmartPark Parking Lot Slot Allocation & Tariff System.
 * All domain rules and calculations are delegated strictly to ParkingLotController.
 */
public class ParkingLotFrame extends JFrame {
    private static final DateTimeFormatter CLOCK_FMT =
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  hh:mm:ss a");

    private final ParkingLotController controller;
    private final List<SlotCard> slotCards;

    // Header & KPI labels
    private JLabel clockLabel;
    private JComboBox<String> policyCombo;
    private JLabel kpiTotalValue;
    private JLabel kpiOccupiedValue;
    private JLabel kpiAvailableValue;
    private JLabel kpiMaintValue;
    private JLabel kpiRevenueValue;
    private JLabel kpiBreakdownLabel;
    private JLabel statusFooterLabel;

    // Entry form inputs
    private JComboBox<VehicleType> vehicleTypeCombo;
    private JTextField regNoField;
    private JTextField ownerField;
    private JTextField phoneField;
    private JCheckBox specialOptionCheck;
    private JCheckBox evOverflowCheck;

    // Quick exit inputs
    private JTextField searchField;
    private JComboBox<String> exitDurationCombo;

    // Tables
    private DefaultTableModel activeTableModel;
    private JTable activeTable;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;
    private DefaultTableModel slotMgmtTableModel;
    private JTable slotMgmtTable;

    public ParkingLotFrame(ParkingLotController controller) {
        super("SmartPark - Parking Lot Slot Allocation & Tariff System");
        this.controller = controller;
        this.slotCards = new ArrayList<SlotCard>();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 790);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_APP);

        add(buildHeaderBar(), BorderLayout.NORTH);

        JPanel mainBody = new JPanel(new BorderLayout(10, 10));
        mainBody.setBackground(Theme.BG_APP);
        mainBody.setBorder(BorderFactory.createEmptyBorder(10, 12, 8, 12));
        mainBody.add(buildKpiStrip(), BorderLayout.NORTH);
        mainBody.add(buildTabbedContent(), BorderLayout.CENTER);
        add(mainBody, BorderLayout.CENTER);

        add(buildFooterBar(), BorderLayout.SOUTH);

        startClockTimer();
        refreshAllViews();
    }

    private JPanel buildHeaderBar() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("SmartPark  |  Parking Lot Slot Allocation & Tariff System");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_WHITE);

        JLabel subtitle = new JLabel("OOP Java Controller  •  Two-Wheelers, Cars & EVs  •  Live Occupancy & Automated Billing");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(new Color(203, 213, 225));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        rightPanel.setOpaque(false);

        JLabel policyLabel = new JLabel("Tariff Policy:");
        policyLabel.setFont(Theme.FONT_LABEL);
        policyLabel.setForeground(Theme.TEXT_WHITE);

        policyCombo = new JComboBox<String>(new String[]{
                "Standard Weekday",
                "Weekend / Peak (+15%)"
        });
        policyCombo.setFont(Theme.FONT_BODY);
        policyCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int idx = policyCombo.getSelectedIndex();
                TariffStrategy strategy = (idx == 1)
                        ? new WeekendTariffStrategy()
                        : new StandardTariffStrategy();
                controller.setTariffStrategy(strategy);
                setFooterStatus("Active tariff policy switched to: " + strategy.getPolicyName());
                refreshActiveTable();
            }
        });

        clockLabel = new JLabel(LocalDateTime.now().format(CLOCK_FMT));
        clockLabel.setFont(Theme.FONT_BODY);
        clockLabel.setForeground(new Color(186, 230, 253));

        rightPanel.add(policyLabel);
        rightPanel.add(policyCombo);
        rightPanel.add(Box.createHorizontalStrut(8));
        rightPanel.add(clockLabel);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel buildKpiStrip() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 5, 10, 0));
        cards.setOpaque(false);

        kpiTotalValue = new JLabel("24", SwingConstants.LEFT);
        kpiOccupiedValue = new JLabel("0", SwingConstants.LEFT);
        kpiAvailableValue = new JLabel("24", SwingConstants.LEFT);
        kpiMaintValue = new JLabel("0", SwingConstants.LEFT);
        kpiRevenueValue = new JLabel("Rs. 0.00", SwingConstants.LEFT);

        cards.add(createKpiCard("TOTAL SLOTS", kpiTotalValue, Theme.ACCENT_BLUE));
        cards.add(createKpiCard("OCCUPIED", kpiOccupiedValue, Theme.STATUS_OCCUPIED_BORDER));
        cards.add(createKpiCard("AVAILABLE", kpiAvailableValue, Theme.STATUS_AVAILABLE_BORDER));
        cards.add(createKpiCard("MAINTENANCE", kpiMaintValue, Theme.STATUS_MAINT_BORDER));
        cards.add(createKpiCard("TOTAL REVENUE", kpiRevenueValue, new Color(109, 40, 217)));

        kpiBreakdownLabel = new JLabel(" ", SwingConstants.LEFT);
        kpiBreakdownLabel.setFont(Theme.FONT_BODY);
        kpiBreakdownLabel.setForeground(Theme.TEXT_SECONDARY);
        kpiBreakdownLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));

        wrapper.add(cards, BorderLayout.CENTER);
        wrapper.add(kpiBreakdownLabel, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel createKpiCard(String caption, JLabel valueLabel, Color accentBarColor) {
        JPanel card = new JPanel(new BorderLayout(4, 2));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentBarColor),
                new CompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                )
        ));

        JLabel title = new JLabel(caption);
        title.setFont(Theme.FONT_SMALL);
        title.setForeground(Theme.TEXT_MUTED);

        valueLabel.setFont(Theme.FONT_KPI_VALUE);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JTabbedPane buildTabbedContent() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_LABEL);

        tabs.addTab("  Dashboard & Slot Grid  ", buildDashboardTab());
        tabs.addTab("  Active Vehicles  ", buildActiveVehiclesTab());
        tabs.addTab("  Tariffs & Revenue Report  ", buildRevenueTab());
        tabs.addTab("  Slot Management  ", buildSlotMgmtTab());

        return tabs;
    }

    private JPanel buildDashboardTab() {
        JPanel dashboard = new JPanel(new BorderLayout(12, 0));
        dashboard.setBackground(Theme.BG_APP);
        dashboard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Center: Floor grids
        JPanel floorsContainer = new JPanel();
        floorsContainer.setLayout(new BoxLayout(floorsContainer, BoxLayout.Y_AXIS));
        floorsContainer.setBackground(Theme.BG_APP);

        int floorCount = controller.getFloorCount();
        for (int f = 1; f <= floorCount; f++) {
            floorsContainer.add(buildFloorPanel(f));
            if (f < floorCount) {
                floorsContainer.add(Box.createVerticalStrut(12));
            }
        }
        floorsContainer.add(Box.createVerticalStrut(8));
        floorsContainer.add(buildLegendPanel());

        JScrollPane gridScroll = new JScrollPane(floorsContainer);
        gridScroll.setBorder(BorderFactory.createEmptyBorder());
        gridScroll.getViewport().setBackground(Theme.BG_APP);
        dashboard.add(gridScroll, BorderLayout.CENTER);

        // Right: Entry & Quick Exit forms
        JPanel rightColumn = new JPanel();
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));
        rightColumn.setBackground(Theme.BG_APP);
        rightColumn.setPreferredSize(new Dimension(335, 500));

        rightColumn.add(buildEntryFormPanel());
        rightColumn.add(Box.createVerticalStrut(12));
        rightColumn.add(buildQuickExitPanel());
        rightColumn.add(Box.createVerticalGlue());

        dashboard.add(rightColumn, BorderLayout.EAST);
        return dashboard;
    }

    private JPanel buildFloorPanel(int floorNumber) {
        String floorName = (floorNumber == 1)
                ? "Floor 1 — Ground Floor (TW / Car / EV)"
                : "Floor " + floorNumber + " — Upper Level (TW / Car / EV)";

        JPanel panel = new JPanel(new GridLayout(3, 4, 8, 8));
        panel.setBackground(Theme.BG_CARD);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER_LIGHT),
                " " + floorName + " ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                Theme.FONT_SECTION,
                Theme.TEXT_PRIMARY
        ));

        List<ParkingSlot> floorSlots = controller.getSlotsForFloor(floorNumber);
        for (final ParkingSlot slot : floorSlots) {
            SlotCard card = new SlotCard(slot, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleSlotCardClick(slot);
                }
            });
            slotCards.add(card);
            panel.add(card);
        }
        return panel;
    }

    private JPanel buildLegendPanel() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        legend.setBackground(Theme.BG_CARD);
        legend.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));

        legend.add(makeLegendChip("Available", Theme.STATUS_AVAILABLE_BG, Theme.STATUS_AVAILABLE_BORDER));
        legend.add(makeLegendChip("Occupied", Theme.STATUS_OCCUPIED_BG, Theme.STATUS_OCCUPIED_BORDER));
        legend.add(makeLegendChip("Maintenance", Theme.STATUS_MAINT_BG, Theme.STATUS_MAINT_BORDER));

        JLabel evNote = new JLabel("* EV charging active  |  [EV CHG] Dedicated charging bay");
        evNote.setFont(Theme.FONT_SMALL);
        evNote.setForeground(Theme.TEXT_MUTED);
        legend.add(evNote);
        return legend;
    }

    private JPanel makeLegendChip(String text, Color bg, Color border) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chip.setOpaque(false);
        JLabel swatch = new JLabel("   ");
        swatch.setOpaque(true);
        swatch.setBackground(bg);
        swatch.setBorder(BorderFactory.createLineBorder(border, 2));
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL);
        label.setForeground(Theme.TEXT_PRIMARY);
        chip.add(swatch);
        chip.add(label);
        return chip;
    }

    private JPanel buildEntryFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG_CARD);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER_LIGHT),
                " Vehicle Entry & Slot Allocation ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                Theme.FONT_SECTION,
                Theme.TEXT_PRIMARY
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 8, 5, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        vehicleTypeCombo = new JComboBox<VehicleType>(VehicleType.values());
        vehicleTypeCombo.setFont(Theme.FONT_BODY);

        regNoField = new JTextField();
        regNoField.setFont(Theme.FONT_BODY);
        ownerField = new JTextField();
        ownerField.setFont(Theme.FONT_BODY);
        phoneField = new JTextField();
        phoneField.setFont(Theme.FONT_BODY);

        specialOptionCheck = new JCheckBox("Request Helmet Locker (+Rs.10)");
        specialOptionCheck.setFont(Theme.FONT_BODY);
        specialOptionCheck.setOpaque(false);

        evOverflowCheck = new JCheckBox("Allow non-charging EV overflow to Car bay");
        evOverflowCheck.setFont(Theme.FONT_SMALL);
        evOverflowCheck.setOpaque(false);
        evOverflowCheck.setSelected(controller.isAllowEvOverflowToCar());
        evOverflowCheck.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controller.setAllowEvOverflowToCar(evOverflowCheck.isSelected());
            }
        });

        vehicleTypeCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSpecialOptionCheckbox();
            }
        });

        int row = 0;
        addFormRow(panel, gc, row++, "Vehicle Type:", vehicleTypeCombo);
        addFormRow(panel, gc, row++, "Reg. Number:", regNoField);
        addFormRow(panel, gc, row++, "Owner Name:", ownerField);
        addFormRow(panel, gc, row++, "Phone (opt.):", phoneField);

        gc.gridx = 0;
        gc.gridy = row++;
        gc.gridwidth = 2;
        panel.add(specialOptionCheck, gc);

        gc.gridy = row++;
        panel.add(evOverflowCheck, gc);

        JButton parkBtn = new JButton("Assign Slot & Issue Ticket");
        parkBtn.setFont(Theme.FONT_LABEL);
        parkBtn.setBackground(Theme.ACCENT_BLUE);
        parkBtn.setForeground(Theme.TEXT_WHITE);
        parkBtn.setOpaque(true);
        parkBtn.setBorderPainted(false);
        parkBtn.setPreferredSize(new Dimension(200, 36));
        parkBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleParkVehicle();
            }
        });

        gc.gridy = row;
        gc.insets = new Insets(10, 8, 8, 8);
        panel.add(parkBtn, gc);

        updateSpecialOptionCheckbox();
        return panel;
    }

    private JPanel buildQuickExitPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG_CARD);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER_LIGHT),
                " Quick Exit & Tariff Billing ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                Theme.FONT_SECTION,
                Theme.TEXT_PRIMARY
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 8, 5, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        searchField = new JTextField();
        searchField.setFont(Theme.FONT_BODY);

        exitDurationCombo = new JComboBox<String>(new String[]{
                "Actual Elapsed Time",
                "Simulate: 10 min (Grace Free)",
                "Simulate: 1 hr",
                "Simulate: 2 hr 30 min",
                "Simulate: 5 hr",
                "Simulate: 14 hr (Daily Cap)"
        });
        exitDurationCombo.setFont(Theme.FONT_BODY);

        int row = 0;
        addFormRow(panel, gc, row++, "Ticket / Reg No:", searchField);
        addFormRow(panel, gc, row++, "Billing Time:", exitDurationCombo);

        JButton calcBtn = new JButton("Calculate Bill & Checkout");
        calcBtn.setFont(Theme.FONT_LABEL);
        calcBtn.setBackground(Theme.STATUS_OCCUPIED_BORDER);
        calcBtn.setForeground(Theme.TEXT_WHITE);
        calcBtn.setOpaque(true);
        calcBtn.setBorderPainted(false);
        calcBtn.setPreferredSize(new Dimension(200, 36));
        calcBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCheckoutFlow(searchField.getText());
            }
        });

        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 2;
        gc.insets = new Insets(10, 8, 8, 8);
        panel.add(calcBtn, gc);

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gc, int row, String labelText, java.awt.Component field) {
        gc.gridwidth = 1;
        gc.gridy = row;

        gc.gridx = 0;
        gc.weightx = 0.36;
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_LABEL);
        label.setForeground(Theme.TEXT_PRIMARY);
        panel.add(label, gc);

        gc.gridx = 1;
        gc.weightx = 0.64;
        panel.add(field, gc);
    }

    private JPanel buildActiveVehiclesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Theme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {
                "Ticket ID", "Slot", "Vehicle Type", "Reg. Number",
                "Owner", "Options", "Entry Time", "Elapsed (min)", "Est. Bill (Rs.)"
        };
        activeTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activeTable = new JTable(activeTableModel);
        activeTable.setRowHeight(26);
        activeTable.setFont(Theme.FONT_BODY);
        activeTable.getTableHeader().setFont(Theme.FONT_LABEL);
        activeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(new JScrollPane(activeTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);

        JButton viewTicketBtn = new JButton("View Entry Ticket");
        viewTicketBtn.setFont(Theme.FONT_BODY);
        viewTicketBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = activeTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(ParkingLotFrame.this, "Select a parked vehicle first.");
                    return;
                }
                String ticketId = String.valueOf(activeTableModel.getValueAt(row, 0));
                try {
                    ParkingTicket t = controller.findActiveTicket(ticketId);
                    ReceiptDialog dlg = new ReceiptDialog(ParkingLotFrame.this,
                            "Entry Ticket - " + t.getTicketId(),
                            t.formatEntryTicketText(),
                            false, controller, t.getTicketId() + "_entry.txt");
                    dlg.setVisible(true);
                } catch (TicketNotFoundException ex) {
                    showError(ex.getMessage());
                }
            }
        });

        JButton checkoutBtn = new JButton("Checkout Selected Vehicle");
        checkoutBtn.setFont(Theme.FONT_LABEL);
        checkoutBtn.setBackground(Theme.ACCENT_BLUE);
        checkoutBtn.setForeground(Theme.TEXT_WHITE);
        checkoutBtn.setOpaque(true);
        checkoutBtn.setBorderPainted(false);
        checkoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = activeTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(ParkingLotFrame.this, "Select a parked vehicle first.");
                    return;
                }
                String ticketId = String.valueOf(activeTableModel.getValueAt(row, 0));
                handleCheckoutFlow(ticketId);
            }
        });

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(Theme.FONT_BODY);
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshActiveTable();
            }
        });

        actions.add(refreshBtn);
        actions.add(viewTicketBtn);
        actions.add(checkoutBtn);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRevenueTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top tariff reference table
        String[] tariffCols = {
                "Vehicle Category", "1st Hour Base (Rs.)", "Addl. Hour (Rs.)",
                "Daily Cap (Rs.)", "Grace Period", "Special Add-On"
        };
        Object[][] tariffRows = {
                {"Two-Wheeler", "15.00", "10.00", "100.00", "15 min Free", "Helmet Locker: +Rs.10 flat"},
                {"Car (Sedan/Hatch/SUV)", "40.00", "25.00", "250.00", "15 min Free", "SUV Wide Bay: +Rs.20 flat"},
                {"Electric Vehicle (EV)", "30.00", "20.00", "220.00", "15 min Free", "EV Charging: Rs.30/started hr"}
        };
        JTable tariffTable = new JTable(new DefaultTableModel(tariffRows, tariffCols) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tariffTable.setRowHeight(25);
        tariffTable.setFont(Theme.FONT_BODY);
        tariffTable.getTableHeader().setFont(Theme.FONT_LABEL);

        JScrollPane tariffScroll = new JScrollPane(tariffTable);
        tariffScroll.setPreferredSize(new Dimension(600, 118));
        tariffScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER_LIGHT),
                " Tariff Rate Card (18% GST Applicable; Weekend/Peak adds 15% on Parking Charge) ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                Theme.FONT_SECTION,
                Theme.TEXT_PRIMARY
        ));
        panel.add(tariffScroll, BorderLayout.NORTH);

        // Completed transactions history table
        String[] histCols = {
                "Ticket ID", "Slot", "Type", "Reg. Number", "Owner",
                "Duration (min)", "Parking (Rs.)", "Add-On (Rs.)", "GST (Rs.)",
                "Total (Rs.)", "Policy", "Payment"
        };
        historyTableModel = new DefaultTableModel(histCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setRowHeight(25);
        historyTable.setFont(Theme.FONT_BODY);
        historyTable.getTableHeader().setFont(Theme.FONT_LABEL);

        JScrollPane histScroll = new JScrollPane(historyTable);
        histScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER_LIGHT),
                " Completed Checkout Transactions ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                Theme.FONT_SECTION,
                Theme.TEXT_PRIMARY
        ));
        panel.add(histScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottom.setOpaque(false);
        JButton exportBtn = new JButton("Export History CSV");
        exportBtn.setFont(Theme.FONT_LABEL);
        exportBtn.setBackground(Theme.ACCENT_BLUE);
        exportBtn.setForeground(Theme.TEXT_WHITE);
        exportBtn.setOpaque(true);
        exportBtn.setBorderPainted(false);
        exportBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new File("smartpark_transactions.csv"));
                if (chooser.showSaveDialog(ParkingLotFrame.this) == JFileChooser.APPROVE_OPTION) {
                    try {
                        controller.exportHistoryCsv(chooser.getSelectedFile());
                        JOptionPane.showMessageDialog(ParkingLotFrame.this,
                                "Transaction log exported to " + chooser.getSelectedFile().getAbsolutePath(),
                                "CSV Exported", JOptionPane.INFORMATION_MESSAGE);
                    } catch (IOException ex) {
                        showError("Failed to export CSV: " + ex.getMessage());
                    }
                }
            }
        });
        bottom.add(exportBtn);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildSlotMgmtTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Theme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Slot ID", "Floor", "Bay Category", "EV Charger", "Status", "Current Vehicle"};
        slotMgmtTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        slotMgmtTable = new JTable(slotMgmtTableModel);
        slotMgmtTable.setRowHeight(25);
        slotMgmtTable.setFont(Theme.FONT_BODY);
        slotMgmtTable.getTableHeader().setFont(Theme.FONT_LABEL);
        slotMgmtTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(new JScrollPane(slotMgmtTable), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        controls.setOpaque(false);

        JButton toggleMaintBtn = new JButton("Toggle Maintenance Status");
        toggleMaintBtn.setFont(Theme.FONT_LABEL);
        toggleMaintBtn.setBackground(Theme.STATUS_MAINT_BORDER);
        toggleMaintBtn.setForeground(Theme.TEXT_WHITE);
        toggleMaintBtn.setOpaque(true);
        toggleMaintBtn.setBorderPainted(false);
        toggleMaintBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = slotMgmtTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(ParkingLotFrame.this, "Select a slot from the table first.");
                    return;
                }
                String slotId = String.valueOf(slotMgmtTableModel.getValueAt(row, 0));
                ParkingSlot slot = controller.findSlotById(slotId);
                if (slot == null) {
                    return;
                }
                try {
                    boolean makeMaint = !slot.isUnderMaintenance();
                    controller.setSlotMaintenance(slotId, makeMaint);
                    refreshAllViews();
                    setFooterStatus("Slot " + slotId + " set to " + slot.getStatus().getLabel() + ".");
                } catch (SlotUnavailableException ex) {
                    showError(ex.getMessage());
                }
            }
        });

        controls.add(toggleMaintBtn);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFooterBar() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.BG_SUBHEADER);
        footer.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

        statusFooterLabel = new JLabel("Ready. Demo vehicles pre-loaded for instant testing.");
        statusFooterLabel.setFont(Theme.FONT_SMALL);
        statusFooterLabel.setForeground(new Color(226, 232, 240));
        footer.add(statusFooterLabel, BorderLayout.WEST);

        JLabel right = new JLabel("Auto-log: parking_history.csv  |  SmartPark v1.0");
        right.setFont(Theme.FONT_SMALL);
        right.setForeground(new Color(148, 163, 184));
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    private void updateSpecialOptionCheckbox() {
        VehicleType type = (VehicleType) vehicleTypeCombo.getSelectedItem();
        if (type == VehicleType.TWO_WHEELER) {
            specialOptionCheck.setText("Request Helmet Locker (+Rs.10 flat)");
        } else if (type == VehicleType.CAR) {
            specialOptionCheck.setText("SUV Wide Bay (+Rs.20 flat)");
        } else {
            specialOptionCheck.setText("Enable EV Charging (Rs.30/started hr)");
        }
        specialOptionCheck.setSelected(type == VehicleType.EV);
    }

    private void handleSlotCardClick(ParkingSlot slot) {
        if (slot.isOccupied() && slot.getParkedVehicle() != null) {
            searchField.setText(slot.getParkedVehicle().getRegistrationNumber());
            handleCheckoutFlow(slot.getParkedVehicle().getRegistrationNumber());
        } else if (slot.isAvailable()) {
            vehicleTypeCombo.setSelectedItem(slot.getAllowedType());
            regNoField.requestFocusInWindow();
            setFooterStatus("Selected " + slot.getAllowedType().getDisplayName()
                    + " entry (nearest available slot e.g. " + slot.getSlotId() + ").");
        } else if (slot.isUnderMaintenance()) {
            JOptionPane.showMessageDialog(this,
                    "Slot " + slot.getSlotId() + " is under maintenance.\nUse the Slot Management tab to re-enable it.",
                    "Slot Maintenance", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleParkVehicle() {
        VehicleType type = (VehicleType) vehicleTypeCombo.getSelectedItem();
        String regNo = regNoField.getText();
        String owner = ownerField.getText();
        String phone = phoneField.getText();
        boolean option = specialOptionCheck.isSelected();

        try {
            Vehicle vehicle;
            if (type == VehicleType.TWO_WHEELER) {
                vehicle = new TwoWheeler(regNo, owner, phone, option);
            } else if (type == VehicleType.CAR) {
                vehicle = new Car(regNo, owner, phone, option);
            } else {
                vehicle = new ElectricVehicle(regNo, owner, phone, option);
            }

            ParkingTicket ticket = controller.parkVehicle(vehicle);
            regNoField.setText("");
            ownerField.setText("");
            phoneField.setText("");
            refreshAllViews();
            setFooterStatus("Assigned " + ticket.getSlot().getSlotId() + " to "
                    + vehicle.getRegistrationNumber() + " (Ticket " + ticket.getTicketId() + ").");

            ReceiptDialog dialog = new ReceiptDialog(
                    this,
                    "Entry Ticket - " + ticket.getTicketId(),
                    ticket.formatEntryTicketText(),
                    false,
                    controller,
                    ticket.getTicketId() + "_entry.txt"
            );
            dialog.setVisible(true);
        } catch (InvalidVehicleException ex) {
            showError(ex.getMessage());
        } catch (ParkingException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCheckoutFlow(String query) {
        try {
            ParkingTicket ticket = controller.findActiveTicket(query);
            LocalDateTime exitTime = resolveExitTime(ticket);
            Receipt preview = controller.previewBill(ticket.getTicketId(), exitTime);

            ReceiptDialog previewDialog = new ReceiptDialog(
                    this,
                    "Checkout Bill Preview - " + ticket.getTicketId(),
                    preview.formatReceiptText("Pending", false),
                    true,
                    controller,
                    ticket.getTicketId() + "_preview.txt"
            );
            previewDialog.setVisible(true);

            if (previewDialog.isPaymentConfirmed()) {
                String method = previewDialog.getSelectedPaymentMethod();
                Receipt finalReceipt = controller.checkoutVehicle(ticket.getTicketId(), exitTime, method);
                searchField.setText("");
                refreshAllViews();
                setFooterStatus("Checked out " + finalReceipt.getVehicle().getRegistrationNumber()
                        + " | Total Paid: Rs. " + String.format("%.2f", finalReceipt.getGrandTotal())
                        + " (" + method + ").");

                ReceiptDialog finalDialog = new ReceiptDialog(
                        this,
                        "Tax Invoice - " + finalReceipt.getTicketId(),
                        finalReceipt.formatReceiptText(method, true),
                        false,
                        controller,
                        finalReceipt.getTicketId() + "_invoice.txt"
                );
                finalDialog.setVisible(true);
            }
        } catch (TicketNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private LocalDateTime resolveExitTime(ParkingTicket ticket) {
        int idx = exitDurationCombo.getSelectedIndex();
        LocalDateTime entry = ticket.getEntryTime();
        switch (idx) {
            case 1:
                return entry.plusMinutes(10);
            case 2:
                return entry.plusMinutes(60);
            case 3:
                return entry.plusMinutes(150);
            case 4:
                return entry.plusMinutes(300);
            case 5:
                return entry.plusMinutes(840);
            default:
                return LocalDateTime.now();
        }
    }

    private void refreshAllViews() {
        refreshKpis();
        for (SlotCard card : slotCards) {
            card.refreshView();
        }
        refreshActiveTable();
        refreshHistoryTable();
        refreshSlotMgmtTable();
    }

    private void refreshKpis() {
        OccupancyStats stats = controller.getOccupancyStats();
        kpiTotalValue.setText(String.valueOf(stats.getTotalSlots()));
        kpiOccupiedValue.setText(stats.getOccupiedSlots()
                + String.format(" (%.0f%%)", stats.getOccupancyPercentage()));
        kpiAvailableValue.setText(String.valueOf(stats.getAvailableSlots()));
        kpiMaintValue.setText(String.valueOf(stats.getMaintenanceSlots()));
        kpiRevenueValue.setText(String.format("Rs. %.2f", stats.getTotalRevenue()));

        kpiBreakdownLabel.setText(String.format(
                "Category Availability  ->   Two-Wheelers: %d/%d free   |   Cars: %d/%d free   |   EVs: %d/%d free   |   Completed Checkouts: %d",
                stats.getAvailableForType(VehicleType.TWO_WHEELER),
                stats.getTotalForType(VehicleType.TWO_WHEELER),
                stats.getAvailableForType(VehicleType.CAR),
                stats.getTotalForType(VehicleType.CAR),
                stats.getAvailableForType(VehicleType.EV),
                stats.getTotalForType(VehicleType.EV),
                stats.getCompletedTransactions()
        ));
    }

    private void refreshActiveTable() {
        activeTableModel.setRowCount(0);
        LocalDateTime now = LocalDateTime.now();
        TariffStrategy strategy = controller.getTariffStrategy();
        for (ParkingTicket t : controller.getActiveTickets()) {
            Receipt est = strategy.calculateReceipt(t, now);
            activeTableModel.addRow(new Object[]{
                    t.getTicketId(),
                    t.getSlot().getSlotId(),
                    t.getVehicle().getVehicleType().getDisplayName(),
                    t.getVehicle().getRegistrationNumber(),
                    t.getVehicle().getOwnerName(),
                    t.getVehicle().getSpecialFeatureSummary(),
                    t.getEntryTime().format(ParkingTicket.DISPLAY_FMT),
                    t.getElapsedMinutes(now),
                    String.format("%.2f", est.getGrandTotal())
            });
        }
    }

    private void refreshHistoryTable() {
        historyTableModel.setRowCount(0);
        for (ParkingTicket t : controller.getCompletedTickets()) {
            historyTableModel.addRow(new Object[]{
                    t.getTicketId(),
                    t.getSlot().getSlotId(),
                    t.getVehicle().getVehicleType().getCodePrefix(),
                    t.getVehicle().getRegistrationNumber(),
                    t.getVehicle().getOwnerName(),
                    t.getDurationMinutes(),
                    String.format("%.2f", t.getParkingFee()),
                    String.format("%.2f", t.getAddOnFee()),
                    String.format("%.2f", t.getGstAmount()),
                    String.format("%.2f", t.getTotalAmount()),
                    t.getTariffPolicyName(),
                    t.getPaymentMethod()
            });
        }
    }

    private void refreshSlotMgmtTable() {
        slotMgmtTableModel.setRowCount(0);
        for (ParkingSlot s : controller.getAllSlots()) {
            String vehicleInfo = (s.getStatus() == SlotStatus.OCCUPIED && s.getParkedVehicle() != null)
                    ? s.getParkedVehicle().getRegistrationNumber() + " (" + s.getParkedVehicle().getOwnerName() + ")"
                    : "-";
            slotMgmtTableModel.addRow(new Object[]{
                    s.getSlotId(),
                    "Floor " + s.getFloorNumber(),
                    s.getAllowedType().getDisplayName(),
                    s.hasChargingPoint() ? "Yes" : "No",
                    s.getStatus().getLabel(),
                    vehicleInfo
            });
        }
    }

    private void startClockTimer() {
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clockLabel.setText(LocalDateTime.now().format(CLOCK_FMT));
            }
        });
        timer.start();
    }

    private void setFooterStatus(String msg) {
        statusFooterLabel.setText(msg);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "SmartPark Notice", JOptionPane.ERROR_MESSAGE);
    }
}
