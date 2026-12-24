package view;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;

import net.miginfocom.swing.MigLayout;

public class ModulePlaceholderPanel extends JPanel {

    public ModulePlaceholderPanel(String moduleTitle, String picName, String description) {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[grow]", "[]8[]24[grow]"));

        add(UiStyleHelper.createPageTitle(moduleTitle), "wrap");
        add(UiStyleHelper.createDivider(), "growx, wrap");

        JPanel infoCard = UiStyleHelper.createBoxPanel();
        infoCard.setLayout(new MigLayout("fill, insets 24", "[grow]", "[]8[]"));

        JLabel title = new JLabel("Menu " + moduleTitle);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(UiStyleHelper.TEXT_PRIMARY);

        JLabel desc = new JLabel("<html><body style='width:520px'>" + description + "</body></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        desc.setForeground(UiStyleHelper.TEXT_SECONDARY);

        infoCard.add(title, "wrap");
        infoCard.add(desc);

        add(infoCard, "growx, aligny top");
    }
}
