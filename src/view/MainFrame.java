package view;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;

public class MainFrame extends JFrame {

    public static final String MENU_DASHBOARD = "DASHBOARD";
    public static final String MENU_DATA_PEMASOK = "DATA_PEMASOK";
    public static final String MENU_DATA_PRODUK = "DATA_PRODUK";
    public static final String MENU_BARANG_MASUK = "BARANG_MASUK";
    public static final String MENU_BARANG_KELUAR = "BARANG_KELUAR";
    public static final String MENU_STOK_SAAT_INI = "STOK_SAAT_INI";
    public static final String MENU_LAPORAN_STOK = "LAPORAN_STOK";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final StokSaatIniPanel stokSaatIniPanel = new StokSaatIniPanel();
    private final LaporanStokPanel laporanStokPanel = new LaporanStokPanel();

    private final PemasokPanel pemasokPanel = new PemasokPanel();
    private final BarangMasukPanel barangMasukPanel = new BarangMasukPanel();

    private String activeMenu = MENU_DASHBOARD;

    public MainFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Delltha Tani - Sistem Manajemen Gudang");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 0, gap 0", "[210!][grow]", "[grow]"));

        add(createSidebar(), "growy");

        contentPanel.setBackground(UiStyleHelper.BG_PAGE);
        contentPanel.add(dashboardPanel, MENU_DASHBOARD);
        contentPanel.add(pemasokPanel, MENU_DATA_PEMASOK);
        contentPanel.add(new PlaceholderPanel("Data Produk"), MENU_DATA_PRODUK);
        contentPanel.add(barangMasukPanel, MENU_BARANG_MASUK);
        contentPanel.add(new PlaceholderPanel("Barang Keluar"), MENU_BARANG_KELUAR);
        contentPanel.add(stokSaatIniPanel, MENU_STOK_SAAT_INI);
        contentPanel.add(laporanStokPanel, MENU_LAPORAN_STOK);

        add(contentPanel, "grow");

        setActiveMenu(MENU_DASHBOARD);

        setMinimumSize(new Dimension(1120, 680));
        setPreferredSize(new Dimension(1200, 720));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new MigLayout("fillx, insets 0, gap 0", "[grow]", "[86!][grow]"));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UiStyleHelper.BORDER_LIGHT));

        // Brand Header
        JPanel brandPanel = new JPanel(new MigLayout("fill, insets 16 18 14 18", "[grow]", "[]2[]"));
        brandPanel.setBackground(Color.WHITE);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyleHelper.BORDER_LIGHT));

        JLabel brandLabel = new JLabel("Delltha Tani", SwingConstants.CENTER);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        brandLabel.setForeground(UiStyleHelper.TEXT_PRIMARY);

        JLabel subBrandLabel = new JLabel("MyGudang", SwingConstants.CENTER);
        subBrandLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subBrandLabel.setForeground(UiStyleHelper.TEXT_SECONDARY);

        brandPanel.add(brandLabel, "growx, wrap");
        brandPanel.add(subBrandLabel, "growx");
        sidebar.add(brandPanel, "growx, wrap");

        // Menu Navigation
        JPanel menuPanel = new JPanel(new MigLayout("fillx, insets 24 22 20 22, gapy 12", "[grow]", ""));
        menuPanel.setBackground(Color.WHITE);

        addNavButton(menuPanel, MENU_DASHBOARD, "Dashboard");
        addNavButton(menuPanel, MENU_DATA_PEMASOK, "Data Pemasok");
        addNavButton(menuPanel, MENU_DATA_PRODUK, "Data Produk");
        addNavButton(menuPanel, MENU_BARANG_MASUK, "Barang Masuk");
        addNavButton(menuPanel, MENU_BARANG_KELUAR, "Barang Keluar");
        addNavButton(menuPanel, MENU_STOK_SAAT_INI, "Stok Saat Ini");
        addNavButton(menuPanel, MENU_LAPORAN_STOK, "Laporan Stok");

        sidebar.add(menuPanel, "growx, aligny top");
        return sidebar;
    }

    private void addNavButton(JPanel container, String key, String label) {
        JButton button = new JButton(label);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; borderColor: #666666; focusedBorderColor: #444444; hoverBackground: #ECECEC");
        navButtons.put(key, button);
        container.add(button, "growx, h 34!, wrap");
    }

    public void setActiveMenu(String menuKey) {
        this.activeMenu = menuKey;
        cardLayout.show(contentPanel, menuKey);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            boolean active = entry.getKey().equals(menuKey);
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

    public void setWebSocketConnected(boolean connected) {
        // Status koneksi dicatat di console agar tampilan UI tetap bersih
    }
}
