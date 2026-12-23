package controller;

import api.DashboardApiClient;
import view.DashboardPanel;
import view.MainFrame;
import worker.dashboard.LoadDashboardWorker;

public class DashboardController {
    private final MainFrame frame;
    private final DashboardPanel panel;
    private final DashboardApiClient apiClient = new DashboardApiClient();

    public DashboardController(MainFrame frame) {
        this.frame = frame;
        this.panel = frame.getDashboardPanel();
        this.panel.getRefreshButton().addActionListener(e -> loadDashboard());
    }

    public void loadDashboard() {
        new LoadDashboardWorker(frame, apiClient, panel::updateSummary).execute();
    }
}
