package org.example;

import javax.swing.*;
import java.awt.*;

public class ClanDungeonDistribution {
    private JFrame frame;
    private JTabbedPane tabbedPane;
    private ClanDataManager dataManager;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClanDungeonDistribution().createAndShowGUI());
    }

    private void createAndShowGUI() {
        frame = new JFrame("Clan Dungeon Pay Dağılım Hesaplayıcı");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);

        dataManager = new ClanDataManager();
        dataManager.loadData();

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Clan Üyeleri", new MembersTab(dataManager, frame));
        tabbedPane.addTab("Dungeon Günleri", new DungeonDaysTab(dataManager, frame));
        tabbedPane.addTab("Hesaplama Sonuçları", new ResultsTab(dataManager, frame));
        tabbedPane.addTab("ACP Hesaplama", new ACPHesaplamaTab()); // Yeni sekme

        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.setVisible(true);
    }
}