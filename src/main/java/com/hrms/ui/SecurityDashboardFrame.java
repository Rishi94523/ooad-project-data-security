package com.hrms.ui;

import com.hrms.app.SecurityDemoFacade;
import com.hrms.app.SecuritySubsystemContext;
import com.hrms.security.model.AuditEntry;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class SecurityDashboardFrame extends JFrame {
    private final SecurityDemoFacade demoFacade;
    private final String runtimeMode;
    private final JTextArea outputArea = new JTextArea();
    private final DefaultTableModel auditTableModel = new DefaultTableModel(
            new Object[]{"User", "Resource", "Action", "Status", "Timestamp"}, 0);

    public SecurityDashboardFrame(SecuritySubsystemContext context) {
        this.demoFacade = context.getDemoFacade();
        this.runtimeMode = context.getRuntimeMode();

        setTitle("HRMS Data Security Subsystem");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainContent(), BorderLayout.CENTER);

        refreshAuditTable();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));

        JLabel title = new JLabel("HRMS Data Security Dashboard", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel(
                "Runnable Java demo for subsystem integration with Employee DB, Self-Service, Succession Planning, and HR Analytics | "
                        + runtimeMode,
                SwingConstants.LEFT
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(70, 70, 70));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.add(title);
        textPanel.add(subtitle);
        header.add(textPanel, BorderLayout.CENTER);
        return header;
    }

    private JSplitPane buildMainContent() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.34);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));

        splitPane.setLeftComponent(buildControlsPanel());
        splitPane.setRightComponent(buildInfoPanel());
        return splitPane;
    }

    private JPanel buildControlsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel sectionTitle = new JLabel("Integration Simulations");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(sectionTitle, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 0, 12));
        buttonPanel.add(createActionButton("Simulate Self-Service Login", demoFacade::simulateSelfServiceLogin));
        buttonPanel.add(createActionButton("Simulate Employee DB Access", demoFacade::simulateEmployeeDatabaseAccess));
        buttonPanel.add(createActionButton("Simulate Succession Access", demoFacade::simulateSuccessionPlanningAccess));
        buttonPanel.add(createActionButton("Simulate Analytics Access", demoFacade::simulateAnalyticsDashboardAccess));
        panel.add(buttonPanel, BorderLayout.CENTER);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        outputArea.setText("Run any integration simulation to see how the subsystem behaves.\nMode: " + runtimeMode);
        panel.add(new JScrollPane(outputArea), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));

        JTextArea integrationGuide = new JTextArea();
        integrationGuide.setEditable(false);
        integrationGuide.setLineWrap(true);
        integrationGuide.setWrapStyleWord(true);
        integrationGuide.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        integrationGuide.setText(
                "Integration guide\n\n"
                        + "1. Employee Database Management\n"
                        + "- Call IAuthorizationService before viewing or updating sensitive employee records.\n"
                        + "- Use IEncryptionService for fields like bank account, national ID, and medical notes.\n"
                        + "- Call IAuditService after every successful or denied access.\n\n"
                        + "2. Employee Self-Service Portal\n"
                        + "- Call IAuthenticationService for login and token validation.\n"
                        + "- Call IAuthorizationService before profile actions.\n"
                        + "- Call IAuditService for profile reads and updates.\n\n"
                        + "3. Succession Planning\n"
                        + "- Reuse IAuthorizationService for successor plan read/update rules.\n"
                        + "- Store confidential readiness notes through ISuccessionPlanRepository using encrypted fields.\n"
                        + "- Call IAuditService for all succession record access.\n\n"
                        + "4. HR Analytics & Reporting\n"
                        + "- Call IAuthorizationService before dashboard view or report export.\n"
                        + "- Use IEncryptionService.mask() for sensitive values inside charts, tables, or exports.\n"
                        + "- Call IAuditService whenever reports are viewed or exported."
        );
        integrationGuide.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JTable auditTable = new JTable(auditTableModel);
        auditTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        auditTable.setFillsViewportHeight(true);
        JScrollPane auditScrollPane = new JScrollPane(auditTable);
        auditScrollPane.setBorder(BorderFactory.createTitledBorder("Recent Audit Log"));

        panel.add(integrationGuide, BorderLayout.CENTER);
        panel.add(auditScrollPane, BorderLayout.SOUTH);
        return panel;
    }

    private JButton createActionButton(String label, IntegrationAction action) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.addActionListener(event -> {
            outputArea.setText(action.run());
            refreshAuditTable();
        });
        return button;
    }

    private void refreshAuditTable() {
        List<AuditEntry> entries = demoFacade.getRecentAuditEntries();
        auditTableModel.setRowCount(0);
        for (AuditEntry entry : entries) {
            auditTableModel.addRow(new Object[]{
                    entry.getUserId(),
                    entry.getResource(),
                    entry.getAction(),
                    entry.getStatus(),
                    entry.getTimestamp()
            });
        }
    }

    @FunctionalInterface
    private interface IntegrationAction {
        String run();
    }
}
