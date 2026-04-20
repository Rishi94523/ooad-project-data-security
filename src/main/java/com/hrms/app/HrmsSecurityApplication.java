package com.hrms.app;

import com.hrms.ui.SecurityDashboardFrame;

import javax.swing.SwingUtilities;

public final class HrmsSecurityApplication {
    private HrmsSecurityApplication() {
    }

    public static void main(String[] args) {
        SecuritySubsystemContext context = SecuritySubsystemContext.createDefault();
        SwingUtilities.invokeLater(() -> new SecurityDashboardFrame(context).setVisible(true));
    }
}
