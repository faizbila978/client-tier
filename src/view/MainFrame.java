package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;

public class MainFrame extends JFrame {
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_PEMASOK = "PEMASOK";
    public static final String CARD_PRODUK = "PRODUK";
    public static final String CARD_BARANG_MASUK = "BARANG_MASUK";
    public static final String CARD_BARANG_KELUAR = "BARANG_KELUAR";
    public static final String CARD_STOK_MENIPIS = "STOK_MENIPIS";
    public static final String CARD_LAPORAN_STOK = "LAPORAN_STOK";

    private final JPanel sidebarPanel = new JPanel();
    private final MigLayout rootLayout = new MigLayout("fill, insets 0, gap 0", "[210!,fill][grow,fill]", "[grow,fill][34!,fill]");
    private final CardLayout contentCardLayout = new CardLayout();
    private final JPanel contentContainer = new JPanel(contentCardLayout);

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final DataProdukPanel dataProdukPanel = new DataProdukPanel();
    private final BarangKeluarPanel barangKeluarPanel = new BarangKeluarPanel();

<<<<<<< HEAD
    private final PemasokPanel pemasokPanel = new PemasokPanel();
    private final BarangMasukPanel barangMasukPanel = new BarangMasukPanel();

    private String activeMenu = MENU_DASHBOARD;
=======
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final JLabel brandSubtitleLabel = new JLabel("MyGudang", SwingConstants.CENTER);

    private final JProgressBar progressBar = new JProgressBar();
    private final JLabel wsStatusLabel = new JLabel("WS: Connecting...");
    private final JLabel recordInfoLabel = new JLabel("Siap");

    private boolean compactSidebar = false;
>>>>>>> 965cb428fd6d7457c5dc5769abdc5fa2645e6626

    public MainFrame() {
        initializeUI();
        setupResponsiveShell();
        showCard(CARD_DASHBOARD);
    }

    private void initializeUI() {
        setTitle("Delltha Tani - Sistem Manajemen Gudang");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UiStyleHelper.BG_PAGE);
        setLayout(rootLayout);

        buildSidebar();
        buildContentCards();

<<<<<<< HEAD
        contentPanel.setBackground(UiStyleHelper.BG_PAGE);
        contentPanel.add(dashboardPanel, MENU_DASHBOARD);
        contentPanel.add(pemasokPanel, MENU_DATA_PEMASOK);
        contentPanel.add(new PlaceholderPanel("Data Produk"), MENU_DATA_PRODUK);
        contentPanel.add(barangMasukPanel, MENU_BARANG_MASUK);
        contentPanel.add(new PlaceholderPanel("Barang Keluar"), MENU_BARANG_KELUAR);
        contentPanel.add(stokSaatIniPanel, MENU_STOK_SAAT_INI);
        contentPanel.add(laporanStokPanel, MENU_LAPORAN_STOK);
=======
        add(sidebarPanel, "growy");
        add(contentContainer, "grow, push, wrap");
        add(buildStatusBar(), "span 2, growx");
>>>>>>> 965cb428fd6d7457c5dc5769abdc5fa2645e6626

        setMinimumSize(new Dimension(760, 560));
        setPreferredSize(new Dimension(1200, 720));
        pack();
        setLocationRelativeTo(null);
    }

    private void buildSidebar() {
        sidebarPanel.setLayout(new MigLayout("fillx, insets 0, gap 0", "[grow]", "[86!][grow]"));
        sidebarPanel.setBackground(Color.WHITE);
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UiStyleHelper.BORDER_LIGHT));

        // Brand Header
        JPanel brandPanel = new JPanel(new MigLayout("fill, insets 16 18 14 18", "[grow]", "[]2[]"));
        brandPanel.setBackground(Color.WHITE);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyleHelper.BORDER_LIGHT));

        JLabel brandLabel = new JLabel("Delltha Tani", SwingConstants.CENTER);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        brandLabel.setForeground(UiStyleHelper.TEXT_PRIMARY);

        brandSubtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        brandSubtitleLabel.setForeground(UiStyleHelper.TEXT_SECONDARY);

        brandPanel.add(brandLabel, "growx, wrap");
        brandPanel.add(brandSubtitleLabel, "growx");
        sidebarPanel.add(brandPanel, "growx, wrap");

        // Menu Navigation
        JPanel menuPanel = new JPanel(new MigLayout("fillx, insets 24 22 20 22, gapy 12", "[grow]", ""));
        menuPanel.setBackground(Color.WHITE);

        addNavButton(menuPanel, CARD_DASHBOARD, "Dashboard");
        addNavButton(menuPanel, CARD_PEMASOK, "Data Pemasok");
        addNavButton(menuPanel, CARD_PRODUK, "Data Produk");
        addNavButton(menuPanel, CARD_BARANG_MASUK, "Barang Masuk");
        addNavButton(menuPanel, CARD_BARANG_KELUAR, "Barang Keluar");
        addNavButton(menuPanel, CARD_STOK_MENIPIS, "Stok Saat Ini");
        addNavButton(menuPanel, CARD_LAPORAN_STOK, "Laporan Stok");

        sidebarPanel.add(menuPanel, "growx, aligny top");
    }

    private void addNavButton(JPanel container, String cardKey, String label) {
        JButton btn = new JButton(label);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; borderColor: #666666; focusedBorderColor: #444444; hoverBackground: #ECECEC");
        btn.addActionListener(e -> showCard(cardKey));
        navButtons.put(cardKey, btn);
        container.add(btn, "growx, h 34!, wrap");
    }

    private void buildContentCards() {
        contentContainer.setBackground(UiStyleHelper.BG_PAGE);
        contentContainer.add(dashboardPanel, CARD_DASHBOARD);
        contentContainer.add(
                new ModulePlaceholderPanel(
                        "Data Pemasok",
                        "Faiz Bilah",
                        "Modul pengelolaan master Data Pemasok sedang dikembangkan pada branch anggota tim terkait. Data pemasok aktif sudah terhubung ke form Data Produk melalui REST API /pemasok."),
                CARD_PEMASOK);
        contentContainer.add(dataProdukPanel, CARD_PRODUK);
        contentContainer.add(
                new ModulePlaceholderPanel(
                        "Barang Masuk",
                        "Faiz Bilah",
                        "Modul pencatatan transaksi Barang Masuk beserta tanggal kedaluwarsa dikerjakan oleh anggota tim terkait."),
                CARD_BARANG_MASUK);
        contentContainer.add(barangKeluarPanel, CARD_BARANG_KELUAR);
        contentContainer.add(
                new ModulePlaceholderPanel(
                        "Stok Saat Ini",
                        "Yayat Aji Hidayat",
                        "Modul pemantauan Stok Menipis dan Habis dikerjakan oleh anggota tim terkait. Status stok otomatis juga dapat dipantau langsung pada tabel Data Produk & kartu Dashboard."),
                CARD_STOK_MENIPIS);
        contentContainer.add(
                new ModulePlaceholderPanel(
                        "Laporan Stok",
                        "Yayat Aji Hidayat",
                        "Modul pencetakan Laporan Stok & Rekap Masuk/Keluar (PDF) dikerjakan oleh anggota tim terkait."),
                CARD_LAPORAN_STOK);
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new MigLayout("insets 5 16 5 16, fillx", "[280!,fill]16[grow][]"));
        bar.setBackground(UiStyleHelper.BG_CARD);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiStyleHelper.BORDER_LIGHT));

        progressBar.setStringPainted(true);
        progressBar.setString("Ready");

        wsStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        wsStatusLabel.setForeground(new Color(181, 71, 8));

        recordInfoLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        recordInfoLabel.setForeground(UiStyleHelper.TEXT_SECONDARY);

        bar.add(progressBar, "h 20!");
        bar.add(wsStatusLabel, "left");
        bar.add(recordInfoLabel, "right");

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(bar, BorderLayout.CENTER);
        return wrapper;
    }

    private void setupResponsiveShell() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean shouldCompact = getWidth() < 920;
                if (shouldCompact != compactSidebar) {
                    compactSidebar = shouldCompact;
                    rootLayout.setColumnConstraints(
                            compactSidebar ? "[155!,fill][grow,fill]" : "[210!,fill][grow,fill]");
                    brandSubtitleLabel.setVisible(!compactSidebar);
                    sidebarPanel.revalidate();
                    revalidate();
                    repaint();
                }
            }
        });
    }

    public void showCard(String cardKey) {
        contentCardLayout.show(contentContainer, cardKey);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            JButton btn = entry.getValue();
            if (active) {
                btn.setBackground(new Color(214, 214, 214));
                btn.setFont(new Font("SansSerif", Font.BOLD, 13));
            } else {
                btn.setBackground(Color.WHITE);
                btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
            }
            btn.setForeground(UiStyleHelper.TEXT_PRIMARY);
        }
    }

<<<<<<< HEAD
    public void setLoadingState(boolean loading, String message) {
        setCursor(loading
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor());
    }

    public Map<String, JButton> getNavButtons() {
        return navButtons;
    }

    public PemasokPanel getPemasokPanel() {
        return pemasokPanel;
    }

    public BarangMasukPanel getBarangMasukPanel() {
        return barangMasukPanel;
    }

    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }

    public StokSaatIniPanel getStokSaatIniPanel() {
        return stokSaatIniPanel;
    }

    public LaporanStokPanel getLaporanStokPanel() {
        return laporanStokPanel;
    }

    public String getActiveMenu() {
        return activeMenu;
    }

=======
>>>>>>> 965cb428fd6d7457c5dc5769abdc5fa2645e6626
    public void setWebSocketConnected(boolean connected) {
        if (connected) {
            wsStatusLabel.setText("Realtime WS: Connected");
            wsStatusLabel.setForeground(new Color(21, 128, 61));
        } else {
            wsStatusLabel.setText("Realtime WS: Reconnecting...");
            wsStatusLabel.setForeground(new Color(180, 35, 24));
        }
    }

    public void setBusyStatus(String message) {
        progressBar.setIndeterminate(true);
        progressBar.setString(message);
    }

    public void setIdleStatus(String message) {
        progressBar.setIndeterminate(false);
        progressBar.setString(message);
    }

    public DashboardPanel getDashboardPanel() { return dashboardPanel; }
    public DataProdukPanel getDataProdukPanel() { return dataProdukPanel; }
    public BarangKeluarPanel getBarangKeluarPanel() { return barangKeluarPanel; }
    public JProgressBar getProgressBar() { return progressBar; }
    public JLabel getRecordInfoLabel() { return recordInfoLabel; }
    public Map<String, JButton> getNavButtons() { return navButtons; }
}
