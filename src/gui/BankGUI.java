package gui;

import model.*;
import service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class BankGUI extends JFrame {
    private static final Color PRIMARY_COLOR = new Color(30, 41, 59);    // Slate 800
    private static final Color ACCENT_COLOR = new Color(37, 99, 235);    // Blue 600
    private static final Color ACCENT_HOVER = new Color(29, 78, 216);    // Blue 700
    private static final Color BG_LIGHT = new Color(241, 245, 249);      // Slate 100
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_MAIN = new Color(15, 23, 42);        // Slate 900
    private static final Color TEXT_MUTED = new Color(100, 116, 139);    // Slate 500
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);  // Emerald 500
    private static final Color DANGER_COLOR = new Color(239, 68, 68);    // Red 500

    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private BankService bankService;

    // Navigation and Layout
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private Map<String, JButton> navButtons = new HashMap<>();

    // Dashboard Components
    private JLabel totalAssetsLabel;
    private JLabel totalCustomersLabel;
    private JLabel totalAccountsLabel;
    private JLabel totalTxnsLabel;
    private DefaultTableModel recentTxnTableModel;

    // Customer Panel Components
    private DefaultTableModel customerTableModel;
    private JTextField customerSearchField;

    // Account Panel Components
    private DefaultTableModel accountTableModel;
    private JComboBox<String> accountTypeFilter;

    // Statement Panel Components
    private JComboBox<String> statementAccountSelect;
    private JComboBox<String> statementFormatSelect;
    private JTextArea statementTextArea;

    public BankGUI() {
        this.bankService = new BankService();
        initWindow();
        initComponents();
        refreshAllData();
        setVisible(true);
    }

    private void initWindow() {
        setTitle("Bank Management System");
        setSize(1100, 720);
        setMinimumSize(new Dimension(950, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Center Content Area with CardLayout
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(BG_LIGHT);

        mainContentPanel.add(createDashboardPanel(), "DASHBOARD");
        mainContentPanel.add(createCustomersPanel(), "CUSTOMERS");
        mainContentPanel.add(createAccountsPanel(), "ACCOUNTS");
        mainContentPanel.add(createOperationsPanel(), "OPERATIONS");
        mainContentPanel.add(createStatementsPanel(), "STATEMENTS");

        add(mainContentPanel, BorderLayout.CENTER);

        // Left Navigation Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        selectNavigation("DASHBOARD");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(PRIMARY_COLOR);

        // Top Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel titleLabel = new JLabel("VaultBank");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Management Suite");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(148, 163, 184));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandPanel.add(titleLabel);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(subtitleLabel);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Nav Items List
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(10, 12, 10, 12));

        String[][] navItems = {
                {"Dashboard", "DASHBOARD", "📊"},
                {"Customers", "CUSTOMERS", "👥"},
                {"Accounts", "ACCOUNTS", "💳"},
                {"Operations", "OPERATIONS", "💸"},
                {"Statements", "STATEMENTS", "📜"}
        };

        for (String[] item : navItems) {
            String name = item[0];
            String card = item[1];
            String icon = item[2];

            JButton btn = new JButton(icon + "  " + name);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setFont(new Font("SansSerif", Font.BOLD, 14));
            btn.setForeground(new Color(203, 213, 225));
            btn.setBackground(PRIMARY_COLOR);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(10, 16, 10, 16));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            btn.addActionListener(e -> selectNavigation(card));
            navButtons.put(card, btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(6));
        }

        sidebar.add(navList, BorderLayout.CENTER);

        // Bottom Tools Panel (Interest & Export)
        JPanel bottomTools = new JPanel(new GridLayout(2, 1, 0, 8));
        bottomTools.setOpaque(false);
        bottomTools.setBorder(new EmptyBorder(15, 12, 20, 12));

        JButton applyInterestBtn = createToolButton("⚡ Apply Interest");
        applyInterestBtn.addActionListener(e -> handleApplyInterest());

        JButton exportCsvBtn = createToolButton("📁 Export CSV");
        exportCsvBtn.addActionListener(e -> handleExportCSV());

        bottomTools.add(applyInterestBtn);
        bottomTools.add(exportCsvBtn);

        sidebar.add(bottomTools, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createToolButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(new Color(51, 65, 85));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void selectNavigation(String cardName) {
        if (cardLayout == null || mainContentPanel == null) return;
        cardLayout.show(mainContentPanel, cardName);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(cardName)) {
                btn.setBackground(ACCENT_COLOR);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(PRIMARY_COLOR);
                btn.setForeground(new Color(203, 213, 225));
            }
        }
        refreshAllData();
    }

    // =========================================================================
    // 1. DASHBOARD PANEL
    // =========================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("System Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(TEXT_MAIN);

        JLabel subtitle = new JLabel("Real-time summary of bank assets, customers, and operations");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Main Center: Stats Cards + Recent Transactions Table
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);

        // 4 Metric Cards
        JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        metricsPanel.setOpaque(false);

        totalAssetsLabel = new JLabel("$0.00");
        totalCustomersLabel = new JLabel("0");
        totalAccountsLabel = new JLabel("0");
        totalTxnsLabel = new JLabel("0");

        metricsPanel.add(createMetricCard("Total Bank Assets", totalAssetsLabel, SUCCESS_COLOR));
        metricsPanel.add(createMetricCard("Total Customers", totalCustomersLabel, ACCENT_COLOR));
        metricsPanel.add(createMetricCard("Active Accounts", totalAccountsLabel, new Color(139, 92, 246)));
        metricsPanel.add(createMetricCard("Total Transactions", totalTxnsLabel, new Color(245, 158, 11)));

        center.add(metricsPanel, BorderLayout.NORTH);

        // Recent Transactions Section
        JPanel recentPanel = new JPanel(new BorderLayout(0, 10));
        recentPanel.setBackground(CARD_BG);
        recentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel recentTitle = new JLabel("Recent Bank Activity");
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        recentTitle.setForeground(TEXT_MAIN);
        recentPanel.add(recentTitle, BorderLayout.NORTH);

        recentTxnTableModel = new DefaultTableModel(new String[]{"Date & Time", "Account No", "Type", "Amount", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(recentTxnTableModel);
        recentPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        center.add(recentPanel, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240)),
                        new EmptyBorder(16, 16, 16, 16)
                )
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(TEXT_MAIN);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // =========================================================================
    // 2. CUSTOMERS PANEL
    // =========================================================================
    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header with Search and Add
        JPanel topBar = new JPanel(new BorderLayout(15, 0));
        topBar.setOpaque(false);

        JLabel title = new JLabel("Customer Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_MAIN);
        topBar.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        customerSearchField = new JTextField(16);
        customerSearchField.putClientProperty("JTextField.placeholderText", "Search name, email, phone...");
        JButton searchBtn = new JButton("Search");
        styleButton(searchBtn, false);
        searchBtn.addActionListener(e -> filterCustomers());

        JButton clearBtn = new JButton("Reset");
        styleButton(clearBtn, false);
        clearBtn.addActionListener(e -> {
            customerSearchField.setText("");
            filterCustomers();
        });

        JButton addCustomerBtn = new JButton("+ New Customer");
        styleButton(addCustomerBtn, true);
        addCustomerBtn.addActionListener(e -> showAddCustomerDialog());

        controls.add(customerSearchField);
        controls.add(searchBtn);
        controls.add(clearBtn);
        controls.add(addCustomerBtn);

        topBar.add(controls, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Table
        customerTableModel = new DefaultTableModel(
                new String[]{"Customer ID", "Full Name", "Email", "Phone", "Address", "Accounts"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(customerTableModel);

        // Double click to view customer accounts
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    int row = table.getSelectedRow();
                    String customerId = (String) customerTableModel.getValueAt(row, 0);
                    showCustomerDetailsDialog(customerId);
                }
            }
        });

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // 3. ACCOUNTS PANEL
    // =========================================================================
    private JPanel createAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout(15, 0));
        topBar.setOpaque(false);

        JLabel title = new JLabel("Bank Accounts");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_MAIN);
        topBar.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        accountTypeFilter = new JComboBox<>(new String[]{"All Types", "Savings", "Checking", "Fixed Deposit"});
        accountTypeFilter.addActionListener(e -> refreshAccountTable());

        JButton newAccountBtn = new JButton("+ Open Account");
        styleButton(newAccountBtn, true);
        newAccountBtn.addActionListener(e -> showOpenAccountDialog());

        JButton closeAccountBtn = new JButton("Close Account");
        closeAccountBtn.setBackground(DANGER_COLOR);
        closeAccountBtn.setForeground(Color.WHITE);
        closeAccountBtn.setFocusPainted(false);
        closeAccountBtn.addActionListener(e -> handleCloseAccountFromTable());

        controls.add(new JLabel("Filter:"));
        controls.add(accountTypeFilter);
        controls.add(newAccountBtn);
        controls.add(closeAccountBtn);

        topBar.add(controls, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Table
        accountTableModel = new DefaultTableModel(
                new String[]{"Account Number", "Customer Name", "Type", "Balance", "Terms / Limits", "Created Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(accountTableModel);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // 4. OPERATIONS PANEL (Deposit, Withdraw, Transfer)
    // =========================================================================
    private JPanel createOperationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Banking Operations");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_MAIN);
        panel.add(title, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));

        tabbedPane.addTab("  Deposit  ", createDepositTab());
        tabbedPane.addTab("  Withdraw  ", createWithdrawTab());
        tabbedPane.addTab("  Transfer  ", createTransferTab());

        panel.add(tabbedPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDepositTab() {
        JPanel card = createFormContainer();

        JComboBox<String> accountCombo = new JComboBox<>();
        JLabel balanceLabel = new JLabel("Current Balance: -");
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        balanceLabel.setForeground(TEXT_MUTED);

        JTextField amountField = new JTextField();
        JButton depositBtn = new JButton("Confirm Deposit");
        styleButton(depositBtn, true);

        // Action when account selected
        accountCombo.addActionListener(e -> {
            String selected = (String) accountCombo.getSelectedItem();
            if (selected != null && selected.contains(" - ")) {
                String accNum = selected.split(" - ")[0].trim();
                Account acc = bankService.getAccount(accNum);
                if (acc != null) {
                    balanceLabel.setText("Current Balance: " + CURRENCY_FORMAT.format(acc.getBalance()));
                }
            }
        });

        depositBtn.addActionListener(e -> {
            String selected = (String) accountCombo.getSelectedItem();
            if (selected == null || !selected.contains(" - ")) {
                JOptionPane.showMessageDialog(this, "Please select an account.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String accNum = selected.split(" - ")[0].trim();
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than $0.00.", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (bankService.deposit(accNum, amount)) {
                    Account acc = bankService.getAccount(accNum);
                    JOptionPane.showMessageDialog(this,
                            String.format("Successfully deposited %s!\nNew Balance: %s",
                                    CURRENCY_FORMAT.format(amount), CURRENCY_FORMAT.format(acc.getBalance())),
                            "Deposit Successful", JOptionPane.INFORMATION_MESSAGE);
                    amountField.setText("");
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this, "Deposit rejected. Ensure the account is active and not Fixed Deposit.", "Deposit Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Add form rows
        addFormRow(card, "Target Account:", accountCombo);
        addFormRow(card, "", balanceLabel);
        addFormRow(card, "Deposit Amount ($):", amountField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 15));
        btnPanel.setOpaque(false);
        btnPanel.add(depositBtn);
        card.add(btnPanel);

        // Keep combo box in sync
        addHierarchyListener(e -> populateAccountCombo(accountCombo, false));

        return wrapFormInPanel(card);
    }

    private JPanel createWithdrawTab() {
        JPanel card = createFormContainer();

        JComboBox<String> accountCombo = new JComboBox<>();
        JLabel infoLabel = new JLabel("Available Balance: -");
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        infoLabel.setForeground(TEXT_MUTED);

        JTextField amountField = new JTextField();
        JButton withdrawBtn = new JButton("Confirm Withdrawal");
        styleButton(withdrawBtn, true);

        accountCombo.addActionListener(e -> {
            String selected = (String) accountCombo.getSelectedItem();
            if (selected != null && selected.contains(" - ")) {
                String accNum = selected.split(" - ")[0].trim();
                Account acc = bankService.getAccount(accNum);
                if (acc != null) {
                    if (acc instanceof CheckingAccount ca) {
                        infoLabel.setText(String.format("Balance: %s | Overdraft Available: %s",
                                CURRENCY_FORMAT.format(ca.getBalance()),
                                CURRENCY_FORMAT.format(ca.getBalance() + ca.getOverdraftLimit())));
                    } else if (acc instanceof FixedDepositAccount fd) {
                        infoLabel.setText(String.format("Balance: %s | Matures: %s (%s)",
                                CURRENCY_FORMAT.format(fd.getBalance()),
                                fd.getMaturityDate().format(DATE_FORMATTER),
                                fd.isMatured() ? "Matured" : "Locked"));
                    } else {
                        infoLabel.setText("Balance: " + CURRENCY_FORMAT.format(acc.getBalance()));
                    }
                }
            }
        });

        withdrawBtn.addActionListener(e -> {
            String selected = (String) accountCombo.getSelectedItem();
            if (selected == null || !selected.contains(" - ")) {
                JOptionPane.showMessageDialog(this, "Please select an account.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String accNum = selected.split(" - ")[0].trim();
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than $0.00.", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (bankService.withdraw(accNum, amount)) {
                    Account acc = bankService.getAccount(accNum);
                    JOptionPane.showMessageDialog(this,
                            String.format("Successfully withdrew %s!\nNew Balance: %s",
                                    CURRENCY_FORMAT.format(amount), CURRENCY_FORMAT.format(acc.getBalance())),
                            "Withdrawal Successful", JOptionPane.INFORMATION_MESSAGE);
                    amountField.setText("");
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Withdrawal failed! Check balance limits, overdraft cap, or fixed deposit maturity status.",
                            "Withdrawal Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        addFormRow(card, "Source Account:", accountCombo);
        addFormRow(card, "", infoLabel);
        addFormRow(card, "Withdrawal Amount ($):", amountField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 15));
        btnPanel.setOpaque(false);
        btnPanel.add(withdrawBtn);
        card.add(btnPanel);

        addHierarchyListener(e -> populateAccountCombo(accountCombo, false));

        return wrapFormInPanel(card);
    }

    private JPanel createTransferTab() {
        JPanel card = createFormContainer();

        JComboBox<String> fromCombo = new JComboBox<>();
        JComboBox<String> toCombo = new JComboBox<>();
        JTextField amountField = new JTextField();
        JButton transferBtn = new JButton("Execute Transfer");
        styleButton(transferBtn, true);

        transferBtn.addActionListener(e -> {
            String fromSel = (String) fromCombo.getSelectedItem();
            String toSel = (String) toCombo.getSelectedItem();

            if (fromSel == null || toSel == null || !fromSel.contains(" - ") || !toSel.contains(" - ")) {
                JOptionPane.showMessageDialog(this, "Please select both source and destination accounts.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String fromAcc = fromSel.split(" - ")[0].trim();
            String toAcc = toSel.split(" - ")[0].trim();

            if (fromAcc.equalsIgnoreCase(toAcc)) {
                JOptionPane.showMessageDialog(this, "Source and destination accounts cannot be the same.", "Invalid Transfer", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Transfer amount must be greater than $0.00.", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (bankService.transfer(fromAcc, toAcc, amount)) {
                    Account src = bankService.getAccount(fromAcc);
                    Account dst = bankService.getAccount(toAcc);

                    JOptionPane.showMessageDialog(this,
                            String.format("Transfer of %s complete!\nSource New Balance: %s\nDestination New Balance: %s",
                                    CURRENCY_FORMAT.format(amount),
                                    CURRENCY_FORMAT.format(src.getBalance()),
                                    CURRENCY_FORMAT.format(dst.getBalance())),
                            "Transfer Successful", JOptionPane.INFORMATION_MESSAGE);
                    amountField.setText("");
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Transfer failed! Verify funds, overdraft limits, and ensure destination is not a Fixed Deposit.",
                            "Transfer Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        addFormRow(card, "Transfer From (Source):", fromCombo);
        addFormRow(card, "Transfer To (Destination):", toCombo);
        addFormRow(card, "Transfer Amount ($):", amountField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 15));
        btnPanel.setOpaque(false);
        btnPanel.add(transferBtn);
        card.add(btnPanel);

        addHierarchyListener(e -> {
            populateAccountCombo(fromCombo, false);
            populateAccountCombo(toCombo, true);
        });

        return wrapFormInPanel(card);
    }

    private JPanel createFormContainer() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(25, 30, 25, 30)
        ));
        card.setMaximumSize(new Dimension(560, 400));
        return card;
    }

    private JPanel wrapFormInPanel(JPanel formCard) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 20));
        wrapper.setOpaque(false);
        wrapper.add(formCard);
        return wrapper;
    }

    private void addFormRow(JPanel container, String labelText, JComponent component) {
        if (!labelText.isEmpty()) {
            JLabel lbl = new JLabel(labelText);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
            lbl.setForeground(TEXT_MAIN);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            container.add(lbl);
            container.add(Box.createVerticalStrut(6));
        }
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        component.setPreferredSize(new Dimension(480, 38));
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(component);
        container.add(Box.createVerticalStrut(14));
    }

    // =========================================================================
    // 5. STATEMENTS PANEL
    // =========================================================================
    private JPanel createStatementsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Top Toolbar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topBar.setOpaque(false);

        statementAccountSelect = new JComboBox<>();
        statementAccountSelect.setPreferredSize(new Dimension(320, 36));

        statementFormatSelect = new JComboBox<>(new String[]{
                "Detailed Statement with Running Balance",
                "Detailed Statement",
                "Simple Statement"
        });
        statementFormatSelect.setPreferredSize(new Dimension(300, 36));

        JButton generateBtn = new JButton("Generate Preview");
        styleButton(generateBtn, true);
        generateBtn.addActionListener(e -> generateStatementPreview());

        JButton saveBtn = new JButton("Save Statement to File");
        styleButton(saveBtn, false);
        saveBtn.addActionListener(e -> saveStatementToFile());

        topBar.add(new JLabel("Account:"));
        topBar.add(statementAccountSelect);
        topBar.add(new JLabel("Format:"));
        topBar.add(statementFormatSelect);
        topBar.add(generateBtn);
        topBar.add(saveBtn);

        panel.add(topBar, BorderLayout.NORTH);

        // Statement Text Preview Area
        statementTextArea = new JTextArea();
        statementTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statementTextArea.setEditable(false);
        statementTextArea.setBackground(new Color(248, 250, 252));
        statementTextArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(statementTextArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void generateStatementPreview() {
        String sel = (String) statementAccountSelect.getSelectedItem();
        if (sel == null || !sel.contains(" - ")) {
            JOptionPane.showMessageDialog(this, "Please select an account.", "No Account Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accNum = sel.split(" - ")[0].trim();
        Account account = bankService.getAccount(accNum);
        if (account == null) return;

        List<Transaction> transactions = bankService.getTransactionHistory(accNum);
        int formatIdx = statementFormatSelect.getSelectedIndex();

        try {
            File tempFile = File.createTempFile("stmt_preview_", ".txt");
            if (formatIdx == 0) {
                StatementPrinter.printStatementWithRunningBalance(account, transactions, tempFile.getAbsolutePath());
            } else if (formatIdx == 1) {
                StatementPrinter.printAccountStatement(account, transactions, tempFile.getAbsolutePath());
            } else {
                StatementPrinter.printSimpleStatement(account, transactions, tempFile.getAbsolutePath());
            }

            // Read temp file into preview
            java.util.Scanner s = new java.util.Scanner(tempFile);
            StringBuilder sb = new StringBuilder();
            while (s.hasNextLine()) {
                sb.append(s.nextLine()).append("\n");
            }
            s.close();
            tempFile.delete();

            statementTextArea.setText(sb.toString());
            statementTextArea.setCaretPosition(0);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error generating statement: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveStatementToFile() {
        if (statementTextArea.getText().trim().isEmpty()) {
            generateStatementPreview();
            if (statementTextArea.getText().trim().isEmpty()) return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Bank Statement");
        fileChooser.setSelectedFile(new File("account_statement.txt"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (java.io.PrintWriter out = new java.io.PrintWriter(fileToSave)) {
                out.print(statementTextArea.getText());
                JOptionPane.showMessageDialog(this, "Statement saved successfully to:\n" + fileToSave.getAbsolutePath(), "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to save statement: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // DIALOGS & ACTIONS
    // =========================================================================
    private void showAddCustomerDialog() {
        JDialog dialog = new JDialog(this, "Add New Customer", true);
        dialog.setSize(440, 380);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();

        addFormRow(panel, "Full Name:", nameField);
        addFormRow(panel, "Email Address:", emailField);
        addFormRow(panel, "Phone Number:", phoneField);
        addFormRow(panel, "Physical Address:", addressField);

        JButton saveBtn = new JButton("Save Customer");
        styleButton(saveBtn, true);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String id = bankService.addCustomer(name, email, phone, address);
            JOptionPane.showMessageDialog(dialog, "Customer added successfully!\nGenerated Customer ID: " + id, "Success", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            refreshAllData();
        });

        panel.add(Box.createVerticalStrut(10));
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(saveBtn);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showOpenAccountDialog() {
        JDialog dialog = new JDialog(this, "Open New Account", true);
        dialog.setSize(460, 420);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JComboBox<String> customerCombo = new JComboBox<>();
        Map<String, Customer> customers = bankService.getAllCustomers();
        for (Customer c : customers.values()) {
            customerCombo.addItem(c.getCustomerId() + " - " + c.getName());
        }

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{
                "Savings Account (4.5% interest, min $100)",
                "Checking Account (1% interest, $500 overdraft)",
                "Fixed Deposit Account (6.5% interest, min $500)"
        });

        JTextField depositField = new JTextField("100.00");
        JTextField termField = new JTextField("12");
        JLabel termLabel = new JLabel("Term Duration (Months):");
        termLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        termLabel.setVisible(false);
        termField.setVisible(false);

        typeCombo.addActionListener(e -> {
            int idx = typeCombo.getSelectedIndex();
            if (idx == 0) {
                depositField.setText("100.00");
                termLabel.setVisible(false);
                termField.setVisible(false);
            } else if (idx == 1) {
                depositField.setText("50.00");
                termLabel.setVisible(false);
                termField.setVisible(false);
            } else {
                depositField.setText("1000.00");
                termLabel.setVisible(true);
                termField.setVisible(true);
            }
            dialog.revalidate();
            dialog.repaint();
        });

        addFormRow(panel, "Customer:", customerCombo);
        addFormRow(panel, "Account Type:", typeCombo);
        addFormRow(panel, "Initial Deposit ($):", depositField);

        panel.add(termLabel);
        panel.add(Box.createVerticalStrut(6));
        termField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        termField.setPreferredSize(new Dimension(480, 38));
        panel.add(termField);
        panel.add(Box.createVerticalStrut(14));

        JButton createBtn = new JButton("Open Account");
        styleButton(createBtn, true);
        createBtn.addActionListener(e -> {
            String custSel = (String) customerCombo.getSelectedItem();
            if (custSel == null) {
                JOptionPane.showMessageDialog(dialog, "Please select or add a customer first.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String custId = custSel.split(" - ")[0].trim();
            int typeIdx = typeCombo.getSelectedIndex();

            try {
                double dep = Double.parseDouble(depositField.getText().trim());
                String accNum = null;

                if (typeIdx == 0) {
                    if (dep < SavingsAccount.MINIMUM_INITIAL_DEPOSIT) {
                        JOptionPane.showMessageDialog(dialog, "Minimum deposit for Savings Account is $" + SavingsAccount.MINIMUM_INITIAL_DEPOSIT, "Error", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    accNum = bankService.createSavingsAccount(custId, dep);
                } else if (typeIdx == 1) {
                    accNum = bankService.createCheckingAccount(custId, dep);
                } else {
                    int term = Integer.parseInt(termField.getText().trim());
                    if (dep < FixedDepositAccount.MINIMUM_INITIAL_DEPOSIT) {
                        JOptionPane.showMessageDialog(dialog, "Minimum deposit for Fixed Deposit is $" + FixedDepositAccount.MINIMUM_INITIAL_DEPOSIT, "Error", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    accNum = bankService.createFixedDepositAccount(custId, dep, term);
                }

                if (accNum != null) {
                    JOptionPane.showMessageDialog(dialog, "Account opened successfully!\nAccount Number: " + accNum, "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to create account. Check parameters.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numeric values.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(createBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void handleCloseAccountFromTable() {
        int selectedRow = -1;
        // Search table for selected row
        for (Component c : mainContentPanel.getComponents()) {
            if (c.isVisible() && c instanceof JPanel p) {
                for (Component sub : p.getComponents()) {
                    if (sub instanceof JPanel card) {
                        for (Component tableScroll : card.getComponents()) {
                            if (tableScroll instanceof JScrollPane sp && sp.getViewport().getView() instanceof JTable tbl) {
                                if (tbl.getModel() == accountTableModel) {
                                    selectedRow = tbl.getSelectedRow();
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedRow == -1) {
            String accInput = JOptionPane.showInputDialog(this, "Enter Account Number to close:");
            if (accInput == null || accInput.trim().isEmpty()) return;
            performAccountClosure(accInput.trim());
        } else {
            String accNum = (String) accountTableModel.getValueAt(selectedRow, 0);
            performAccountClosure(accNum);
        }
    }

    private void performAccountClosure(String accountNumber) {
        Account account = bankService.getAccount(accountNumber);
        if (account == null) {
            JOptionPane.showMessageDialog(this, "Account not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!account.isActive()) {
            JOptionPane.showMessageDialog(this, "Account is already closed.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (Math.abs(account.getBalance()) > 0.001) {
            if (account.getBalance() > 0) {
                int res = JOptionPane.showConfirmDialog(this,
                        String.format("Account has a remaining balance of %s.\nWould you like to withdraw this balance now to allow closing?",
                                CURRENCY_FORMAT.format(account.getBalance())),
                        "Remaining Balance", JOptionPane.YES_NO_OPTION);
                if (res == JOptionPane.YES_OPTION) {
                    if (bankService.withdraw(accountNumber, account.getBalance())) {
                        JOptionPane.showMessageDialog(this, "Remaining balance withdrawn ($0.00). Proceeding with closure.");
                    } else {
                        JOptionPane.showMessageDialog(this, "Withdrawal failed. Account cannot be closed.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else {
                    return;
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        String.format("Account is in debt with an outstanding negative balance (%s).\nPlease deposit funds to clear the balance before closing.",
                                CURRENCY_FORMAT.format(account.getBalance())),
                        "Unpaid Overdraft", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to close account " + accountNumber + "?", "Confirm Closure", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (bankService.closeAccount(accountNumber)) {
                JOptionPane.showMessageDialog(this, "Account closed successfully.", "Closed", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to close account.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showCustomerDetailsDialog(String customerId) {
        Customer customer = bankService.getCustomer(customerId);
        if (customer == null) return;

        JDialog dialog = new JDialog(this, "Customer Profile - " + customer.getName(), true);
        dialog.setSize(560, 420);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        infoPanel.add(new JLabel("Customer ID:"));
        infoPanel.add(new JLabel(customer.getCustomerId()));
        infoPanel.add(new JLabel("Full Name:"));
        infoPanel.add(new JLabel(customer.getName()));
        infoPanel.add(new JLabel("Email Address:"));
        infoPanel.add(new JLabel(customer.getEmail()));
        infoPanel.add(new JLabel("Phone & Address:"));
        infoPanel.add(new JLabel(customer.getPhone() + " (" + customer.getAddress() + ")"));

        content.add(infoPanel, BorderLayout.NORTH);

        DefaultTableModel customerAccModel = new DefaultTableModel(new String[]{"Account Number", "Type", "Balance", "Status"}, 0);
        List<Account> accounts = bankService.getCustomerAccounts(customerId);
        for (Account a : accounts) {
            customerAccModel.addRow(new Object[]{
                    a.getAccountNumber(),
                    a.getAccountType(),
                    CURRENCY_FORMAT.format(a.getBalance()),
                    a.isActive() ? "Active" : "Closed"
            });
        }

        JTable table = createStyledTable(customerAccModel);
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        dialog.add(content);
        dialog.setVisible(true);
    }

    private void handleApplyInterest() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to apply interest to ALL active accounts?",
                "Confirm Interest Calculation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            bankService.applyInterestToAll();
            JOptionPane.showMessageDialog(this, "Interest successfully applied to all eligible accounts!", "Interest Applied", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        }
    }

    private void handleExportCSV() {
        bankService.exportDataToCSV();
        JOptionPane.showMessageDialog(this,
                "Data successfully exported to:\n• customers.csv\n• accounts.csv\n• transactions.csv",
                "CSV Export Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    // =========================================================================
    // REFRESH & DATA POPULATION
    // =========================================================================
    private void refreshAllData() {
        if (totalAssetsLabel == null || recentTxnTableModel == null) return;
        // 1. Refresh Top Stats
        totalAssetsLabel.setText(CURRENCY_FORMAT.format(bankService.getTotalBankBalance()));
        Map<String, Customer> customers = bankService.getAllCustomers();
        totalCustomersLabel.setText(String.valueOf(customers.size()));

        Map<String, Account> accounts = bankService.getAllAccounts();
        long activeAccounts = accounts.values().stream().filter(Account::isActive).count();
        totalAccountsLabel.setText(String.valueOf(activeAccounts));

        List<Transaction> allTxns = bankService.getAllTransactions();
        totalTxnsLabel.setText(String.valueOf(allTxns.size()));

        // 2. Refresh Recent Transactions Table
        recentTxnTableModel.setRowCount(0);
        int limit = Math.min(15, allTxns.size());
        for (int i = 0; i < limit; i++) {
            Transaction t = allTxns.get(i);
            recentTxnTableModel.addRow(new Object[]{
                    t.getFormattedDate(),
                    t.getAccountNumber(),
                    t.getType(),
                    CURRENCY_FORMAT.format(t.getAmount()),
                    t.getDescription()
            });
        }

        // 3. Refresh Customer Table
        filterCustomers();

        // 4. Refresh Accounts Table
        refreshAccountTable();

        // 5. Refresh combo boxes
        if (statementAccountSelect != null) {
            populateAccountCombo(statementAccountSelect, false);
        }
    }

    private void filterCustomers() {
        if (customerTableModel == null) return;
        customerTableModel.setRowCount(0);
        String keyword = customerSearchField != null ? customerSearchField.getText().trim() : "";

        List<Customer> list = keyword.isEmpty() ?
                new ArrayList<>(bankService.getAllCustomers().values()) :
                bankService.searchCustomers(keyword);

        for (Customer c : list) {
            customerTableModel.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getName(),
                    c.getEmail(),
                    c.getPhone(),
                    c.getAddress(),
                    c.getAccountNumbers().size()
            });
        }
    }

    private void refreshAccountTable() {
        if (accountTableModel == null) return;
        accountTableModel.setRowCount(0);

        String filter = accountTypeFilter != null ? (String) accountTypeFilter.getSelectedItem() : "All Types";
        Map<String, Account> accounts = bankService.getAllAccounts();

        for (Account a : accounts.values()) {
            if (filter != null && !filter.equals("All Types") && !a.getAccountType().equalsIgnoreCase(filter)) {
                continue;
            }

            Customer c = bankService.getCustomer(a.getCustomerId());
            String custName = c != null ? c.getName() : a.getCustomerId();

            String terms = "-";
            if (a instanceof CheckingAccount ca) {
                terms = "Overdraft: " + CURRENCY_FORMAT.format(ca.getOverdraftLimit());
            } else if (a instanceof SavingsAccount sa) {
                terms = "Min Bal: " + CURRENCY_FORMAT.format(sa.getMinimumBalance());
            } else if (a instanceof FixedDepositAccount fd) {
                terms = fd.getTermMonths() + " mo (Matures: " + fd.getMaturityDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ")";
            }

            accountTableModel.addRow(new Object[]{
                    a.getAccountNumber(),
                    custName,
                    a.getAccountType(),
                    CURRENCY_FORMAT.format(a.getBalance()),
                    terms,
                    a.getCreatedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    a.isActive() ? "ACTIVE" : "CLOSED"
            });
        }
    }

    private void populateAccountCombo(JComboBox<String> combo, boolean excludeFixedDeposit) {
        String currentSel = (String) combo.getSelectedItem();
        combo.removeAllItems();

        Map<String, Account> accounts = bankService.getAllAccounts();
        for (Account a : accounts.values()) {
            if (!a.isActive()) continue;
            if (excludeFixedDeposit && a instanceof FixedDepositAccount) continue;

            Customer c = bankService.getCustomer(a.getCustomerId());
            String name = c != null ? c.getName() : "";
            combo.addItem(String.format("%s - %s (%s, %s)",
                    a.getAccountNumber(), name, a.getAccountType(), CURRENCY_FORMAT.format(a.getBalance())));
        }

        if (currentSel != null) {
            combo.setSelectedItem(currentSel);
        }
    }

    // =========================================================================
    // UI STYLING HELPERS
    // =========================================================================
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(TEXT_MAIN);
        table.setShowVerticalLines(false);

        // Header Styling
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT_MAIN);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        // Center align certain columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        return table;
    }

    private void styleButton(JButton btn, boolean isPrimary) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));

        if (isPrimary) {
            btn.setBackground(ACCENT_COLOR);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(TEXT_MAIN);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    new EmptyBorder(7, 15, 7, 15)
            ));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new BankGUI();
        });
    }
}
