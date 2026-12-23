package view;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;

import net.miginfocom.swing.MigLayout;

public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String menuTitle) {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]24[grow]"));

        add(UiStyleHelper.createPageTitle(menuTitle), "wrap");
        add(UiStyleHelper.createDivider(), "growx, wrap");

        JPanel infoCard = UiStyleHelper.createBoxPanel();
        infoCard.setLayout(new MigLayout("fill, insets 24", "[grow]", "[]8[]"));

        JLabel title = new JLabel("Menu " + menuTitle);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(UiStyleHelper.TEXT_PRIMARY);

        JLabel desc = new JLabel("Halaman ini disediakan sebagai slot navigasi untuk anggota tim lain.");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        desc.setForeground(UiStyleHelper.TEXT_SECONDARY);

        infoCard.add(title, "wrap");
        infoCard.add(desc);

        add(infoCard, "growx, aligny top");
    }
}
