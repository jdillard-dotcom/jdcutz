package edu.guilford;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class BarberShopGUI extends JFrame {
    private final ShopDataManager dataManager = new ShopDataManager();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);

    private String loggedInCustomer = "";
    private String loggedInBarber = "";

    // Customer Portal Components
    private JComboBox<String> barberBox, dateBox, timeBox, tipBox;
    private JRadioButton fadeButton, lineUpButton, beardButton;
    private JCheckBox towelBox, shampooBox, enhancementBox;
    private JTextArea receiptArea;
    private DefaultListModel<Appointment> pastAppointmentsModel;
    private JList<Appointment> pastAppointmentsList;

    // Barber Portal Components
    private DefaultTableModel barberTableModel;
    private JComboBox<String> barberDateFilter;

    // Manager Portal Components
    private DefaultTableModel managerTableModel;
    private JLabel revenueLabel;

    public BarberShopGUI() {
        setTitle("JDCutz Barbershop Management System");
        setSize(820, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainContainer.add(buildRoleSelectionPanel(), "ROLE_SELECT");
        mainContainer.add(buildCustomerAuthPanel(), "CUSTOMER_AUTH");
        mainContainer.add(buildCustomerDashboardPanel(), "CUSTOMER_DASH");
        mainContainer.add(buildBarberLoginPanel(), "BARBER_LOGIN");
        mainContainer.add(buildBarberDashboardPanel(), "BARBER_DASH");
        mainContainer.add(buildManagerLoginPanel(), "MANAGER_LOGIN");
        mainContainer.add(buildManagerDashboardPanel(), "MANAGER_DASH");

        add(mainContainer);
        cardLayout.show(mainContainer, "ROLE_SELECT");
    }

    // 1. LAUNCH SCREEN: ROLE SELECTION
    private JPanel buildRoleSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Welcome to JDCutz Barbershop", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel subtitle = new JLabel("Select your portal to continue:", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        gbc.gridy = 1;
        panel.add(subtitle, gbc);

        JButton custBtn = new JButton("Customer Portal (Book & View History)");
        custBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        custBtn.addActionListener(e -> cardLayout.show(mainContainer, "CUSTOMER_AUTH"));
        gbc.gridy = 2;
        panel.add(custBtn, gbc);

        JButton barberBtn = new JButton("Barber Portal (View My Schedule)");
        barberBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        barberBtn.addActionListener(e -> cardLayout.show(mainContainer, "BARBER_LOGIN"));
        gbc.gridy = 3;
        panel.add(barberBtn, gbc);

        JButton mgrBtn = new JButton("Shop Manager Portal (Schedules, Availability & Exports)");
        mgrBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        mgrBtn.addActionListener(e -> cardLayout.show(mainContainer, "MANAGER_LOGIN"));
        gbc.gridy = 4;
        panel.add(mgrBtn, gbc);

        return panel;
    }

    // 2. CUSTOMER LOGIN / REGISTRATION
    private JPanel buildCustomerAuthPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel header = new JLabel("Customer Login / Registration", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(header, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        panel.add(new JLabel("Username (demo: alex):"), gbc);
        JTextField userField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password (demo: 1234):"), gbc);
        JPasswordField passField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (dataManager.authenticateCustomer(user, pass)) {
                loggedInCustomer = user;
                refreshCustomerHistory();
                cardLayout.show(mainContainer, "CUSTOMER_DASH");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login. Try 'alex' / '1234' or Register.");
            }
        });
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(loginBtn, gbc);

        JButton regBtn = new JButton("Register New Account");
        regBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter both a username and password.");
            } else if (dataManager.registerCustomer(user, pass)) {
                loggedInCustomer = user;
                refreshCustomerHistory();
                JOptionPane.showMessageDialog(this, "Account created! Welcome, " + user);
                cardLayout.show(mainContainer, "CUSTOMER_DASH");
            } else {
                JOptionPane.showMessageDialog(this, "Username already exists.");
            }
        });
        gbc.gridx = 1;
        panel.add(regBtn, gbc);

        JButton backBtn = new JButton("<- Back to Role Selection");
        backBtn.addActionListener(e -> cardLayout.show(mainContainer, "ROLE_SELECT"));
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(backBtn, gbc);

        return panel;
    }

    // 3. CUSTOMER DASHBOARD (NEW BOOKING + PAST APPOINTMENTS)
    private JPanel buildCustomerDashboardPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(new JLabel("Customer Booking & History Portal"), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> cardLayout.show(mainContainer, "ROLE_SELECT"));
        topBar.add(logoutBtn, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(430);

        // Left: Booking Form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JPanel btPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        btPanel.setBorder(BorderFactory.createTitledBorder("1. Barber, Date & Time"));
        btPanel.add(new JLabel("Select Barber:"));
// Instead of: dataManager.barbers.toArray(new String[0])
// Use:
barberBox = new JComboBox<>(dataManager.barbers.toArray(String[]::new));        btPanel.add(barberBox);

        btPanel.add(new JLabel("Select Date:"));
        dateBox = new JComboBox<>(new String[]{"2026-12-04", "2026-12-05", "2026-12-06", "2026-12-07"});
        btPanel.add(dateBox);

        btPanel.add(new JLabel("Select Time:"));
        timeBox = new JComboBox<>(dataManager.timeSlots.toArray(String[]::new));
        btPanel.add(timeBox);
        formPanel.add(btPanel);

        JPanel pkgPanel = new JPanel(new GridLayout(1, 3));
        pkgPanel.setBorder(BorderFactory.createTitledBorder("2. Haircut Package"));
        fadeButton = new JRadioButton("Fade ($30)", true);
        lineUpButton = new JRadioButton("Line-Up ($15)");
        beardButton = new JRadioButton("Beard Trim ($20)");
        ButtonGroup bg = new ButtonGroup();
        bg.add(fadeButton); bg.add(lineUpButton); bg.add(beardButton);
        pkgPanel.add(fadeButton); pkgPanel.add(lineUpButton); pkgPanel.add(beardButton);
        formPanel.add(pkgPanel);

        JPanel addOnPanel = new JPanel(new GridLayout(1, 3));
        addOnPanel.setBorder(BorderFactory.createTitledBorder("3. Add-ons"));
        towelBox = new JCheckBox("Hot Towel ($5)");
        shampooBox = new JCheckBox("Shampoo ($7)");
        enhancementBox = new JCheckBox("Enhancement ($5)");
        addOnPanel.add(towelBox); addOnPanel.add(shampooBox); addOnPanel.add(enhancementBox);
        formPanel.add(addOnPanel);

        JPanel tipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tipPanel.setBorder(BorderFactory.createTitledBorder("4. Tip Option"));
        tipPanel.add(new JLabel("Tip %: "));
        tipBox = new JComboBox<>(new String[]{"0%", "15%", "18%", "20%"});
        tipPanel.add(tipBox);
        formPanel.add(tipPanel);

        JButton bookBtn = new JButton("Confirm Appointment & Save Receipt");
        bookBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        bookBtn.addActionListener(e -> bookAppointment());
        formPanel.add(bookBtn);

        receiptArea = new JTextArea(12, 30);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        formPanel.add(new JScrollPane(receiptArea));

        splitPane.setLeftComponent(formPanel);

        // Right: Past Appointments & Quick Rebook
        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyPanel.setBorder(BorderFactory.createTitledBorder("Your Past Appointments"));
        pastAppointmentsModel = new DefaultListModel<>();
        pastAppointmentsList = new JList<>(pastAppointmentsModel);
        historyPanel.add(new JScrollPane(pastAppointmentsList), BorderLayout.CENTER);

        JButton rebookBtn = new JButton("Load Selected Past Appointment");
        rebookBtn.addActionListener(e -> loadSelectedPastAppointment());
        historyPanel.add(rebookBtn, BorderLayout.SOUTH);

        splitPane.setRightComponent(historyPanel);
        root.add(splitPane, BorderLayout.CENTER);
        return root;
    }

    private void bookAppointment() {
        String barber = (String) barberBox.getSelectedItem();
        String date = (String) dateBox.getSelectedItem();
        String time = (String) timeBox.getSelectedItem();

        if (!dataManager.isSlotAvailable(barber, date, time)) {
            JOptionPane.showMessageDialog(this,
                    "Sorry! " + barber + " is unavailable or already booked on " + date + " at " + time + ".",
                    "Slot Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        String pkgName;
        if (fadeButton.isSelected()) {
            pkgName = "Fade";
            subtotal = subtotal.add(new BigDecimal("30.00"));
        } else if (lineUpButton.isSelected()) {
            pkgName = "Line-Up";
            subtotal = subtotal.add(new BigDecimal("15.00"));
        } else {
            pkgName = "Beard Trim";
            subtotal = subtotal.add(new BigDecimal("20.00"));
        }

        List<String> selectedAddOns = new ArrayList<>();
        if (towelBox.isSelected()) { selectedAddOns.add("Hot Towel"); subtotal = subtotal.add(new BigDecimal("5.00")); }
        if (shampooBox.isSelected()) { selectedAddOns.add("Shampoo"); subtotal = subtotal.add(new BigDecimal("7.00")); }
        if (enhancementBox.isSelected()) { selectedAddOns.add("Hair Enhancement"); subtotal = subtotal.add(new BigDecimal("5.00")); }

        String tipStr = (String) tipBox.getSelectedItem();
        BigDecimal tipRate = switch (tipStr) {
            case "15%" -> new BigDecimal("0.15");
            case "18%" -> new BigDecimal("0.18");
            case "20%" -> new BigDecimal("0.20");
            default -> BigDecimal.ZERO;
        };

        BigDecimal tipAmount = subtotal.multiply(tipRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tipAmount);
        String aptId = "APT-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        Appointment apt = new Appointment(aptId, loggedInCustomer, barber, date, time, pkgName, selectedAddOns, total);
        dataManager.addAppointment(apt);
        refreshCustomerHistory();

String receipt = """
        ========= JDCUTZ RECEIPT =========
        Booking ID: %s
        Customer:   %s
        Barber:     %s
        When:       %s at %s
        ----------------------------------
        Package:    %s
        Add-ons:    %s
        Tip (%s):  $%s
        ----------------------------------
        TOTAL PAID: $%s
        ==================================
        """.formatted(aptId, loggedInCustomer, barber, date, time, pkgName,
                      (selectedAddOns.isEmpty() ? "None" : String.join(", ", selectedAddOns)),
                      tipStr, tipAmount, total);
        receiptArea.setText(receipt);
    }

private void refreshCustomerHistory() {
    pastAppointmentsModel.clear();
    for (Object obj : dataManager.getAppointmentsForCustomer(loggedInCustomer)) {
        Appointment a = (Appointment) obj;
        pastAppointmentsModel.addElement(a);
    }
}

    private void loadSelectedPastAppointment() {
Appointment selected = (Appointment) pastAppointmentsList.getSelectedValue();        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a past appointment from the list first.");
            return;
        }
        barberBox.setSelectedItem(selected.getBarber());
        switch (selected.getPackageName()) {
    case "Fade" -> fadeButton.setSelected(true);
    case "Line-Up" -> lineUpButton.setSelected(true);
    default -> beardButton.setSelected(true);
}
        towelBox.setSelected(selected.getAddOns().contains("Hot Towel"));
        shampooBox.setSelected(selected.getAddOns().contains("Shampoo"));
        enhancementBox.setSelected(selected.getAddOns().contains("Hair Enhancement"));
        JOptionPane.showMessageDialog(this, "Loaded preferences from " + selected.getId() + "! Pick a new date/time and confirm.");
    }

    // 4. BARBER LOGIN & DASHBOARD
    private JPanel buildBarberLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        panel.add(new JLabel("Select Barber Profile:"), gbc);
JComboBox<String> selectBarber = new JComboBox<>(dataManager.barbers.toArray(String[]::new));        gbc.gridx = 1;
        panel.add(selectBarber, gbc);

        JButton enterBtn = new JButton("View My Schedule");
        enterBtn.addActionListener(e -> {
            loggedInBarber = (String) selectBarber.getSelectedItem();
            refreshBarberSchedule();
            cardLayout.show(mainContainer, "BARBER_DASH");
        });
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(enterBtn, gbc);

        JButton backBtn = new JButton("<- Back");
        backBtn.addActionListener(e -> cardLayout.show(mainContainer, "ROLE_SELECT"));
        gbc.gridy = 2;
        panel.add(backBtn, gbc);
        return panel;
    }

    private JPanel buildBarberDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter by Date:"));
        barberDateFilter = new JComboBox<>(new String[]{"ALL DATES", "2026-12-04", "2026-12-05", "2026-12-06", "2026-12-07"});
        barberDateFilter.addActionListener(e -> refreshBarberSchedule());
        top.add(barberDateFilter);

        JButton backBtn = new JButton("Logout");
        backBtn.addActionListener(e -> cardLayout.show(mainContainer, "ROLE_SELECT"));
        top.add(backBtn);
        panel.add(top, BorderLayout.NORTH);

        barberTableModel = new DefaultTableModel(new String[]{"ID", "Date", "Time", "Customer", "Service", "Add-ons", "Total"}, 0);
        panel.add(new JScrollPane(new JTable(barberTableModel)), BorderLayout.CENTER);
        return panel;
    }

private void refreshBarberSchedule() {
    barberTableModel.setRowCount(0);
    String filter = (String) barberDateFilter.getSelectedItem();
    for (Object obj : dataManager.getAppointmentsForBarber(loggedInBarber)) {
        Appointment a = (Appointment) obj;
        if ("ALL DATES".equals(filter) || a.getDate().equals(filter)) {
            barberTableModel.addRow(new Object[]{
                    a.getId(), a.getDate(), a.getTimeSlot(), a.getCustomerUsername(),
                    a.getPackageName(), String.join(", ", a.getAddOns()), "$" + a.getTotal()
            });
        }
    }
}

    // 5. MANAGER LOGIN & DASHBOARD
    private JPanel buildManagerLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        panel.add(new JLabel("Manager PIN (demo: admin):"), gbc);
        JPasswordField pinField = new JPasswordField(12);
        gbc.gridx = 1;
        panel.add(pinField, gbc);

        JButton loginBtn = new JButton("Access Manager Dashboard");
        loginBtn.addActionListener(e -> {
            if ("admin".equals(new String(pinField.getPassword()))) {
                refreshManagerDashboard();
                cardLayout.show(mainContainer, "MANAGER_DASH");
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect PIN. Use 'admin'.");
            }
        });
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        JButton backBtn = new JButton("<- Back");
        backBtn.addActionListener(e -> cardLayout.show(mainContainer, "ROLE_SELECT"));
        gbc.gridy = 2;
        panel.add(backBtn, gbc);
        return panel;
    }

    private JPanel buildManagerDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout());
        revenueLabel = new JLabel("Shop Overview");
        revenueLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        top.add(revenueLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> cardLayout.show(mainContainer, "ROLE_SELECT"));
        top.add(logoutBtn, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        managerTableModel = new DefaultTableModel(new String[]{"ID", "Barber", "Date", "Time", "Customer", "Service", "Total"}, 0);
        panel.add(new JScrollPane(new JTable(managerTableModel)), BorderLayout.CENTER);

        // Availability & Export Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> mgrBarber = new JComboBox<>(dataManager.barbers.toArray(String[]::new));
JComboBox<String> mgrDate = new JComboBox<>(new String[]{"2026-12-04", "2026-12-05", "2026-12-06", "2026-12-07"});
JComboBox<String> mgrTime = new JComboBox<>(dataManager.timeSlots.toArray(String[]::new));
        JButton blockBtn = new JButton("Mark Unavailable");
        blockBtn.addActionListener(e -> {
            dataManager.setSlotBlocked((String) mgrBarber.getSelectedItem(), (String) mgrDate.getSelectedItem(), (String) mgrTime.getSelectedItem(), true);
            JOptionPane.showMessageDialog(this, "Slot marked UNAVAILABLE.");
        });

        JButton unblockBtn = new JButton("Mark Available");
        unblockBtn.addActionListener(e -> {
            dataManager.setSlotBlocked((String) mgrBarber.getSelectedItem(), (String) mgrDate.getSelectedItem(), (String) mgrTime.getSelectedItem(), false);
            JOptionPane.showMessageDialog(this, "Slot marked AVAILABLE.");
        });

        JButton exportBtn = new JButton("Export Summary CSV");
        exportBtn.addActionListener(e -> {
            try {
        String path = dataManager.exportManagerSummary("manager_summary_export.csv");
        JOptionPane.showMessageDialog(this, "Exported successfully to:\n" + path);
    } catch (IOException ex) {
        JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
    }
        });

        controls.add(mgrBarber);
        controls.add(mgrDate);
        controls.add(mgrTime);
        controls.add(blockBtn);
        controls.add(unblockBtn);
        controls.add(exportBtn);
        panel.add(controls, BorderLayout.SOUTH);

        return panel;
    }

private void refreshManagerDashboard() {
    managerTableModel.setRowCount(0);
    BigDecimal totalRev = BigDecimal.ZERO;
    for (Object obj : dataManager.getAllAppointments()) {
        Appointment a = (Appointment) obj;
        totalRev = totalRev.add(a.getTotal());
        managerTableModel.addRow(new Object[]{
                a.getId(), a.getBarber(), a.getDate(), a.getTimeSlot(),
                a.getCustomerUsername(), a.getPackageName(), "$" + a.getTotal()
        });
    }
    revenueLabel.setText("All Shop Appointments (" + dataManager.getAllAppointments().size() + ") | Total Revenue: $" + totalRev);
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BarberShopGUI().setVisible(true));
    }
}