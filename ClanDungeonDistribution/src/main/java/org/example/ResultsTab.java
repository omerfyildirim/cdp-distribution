package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class ResultsTab extends JPanel {
    private ClanDataManager dataManager;
    private JFrame parentFrame;
    private DefaultTableModel tableModel;
    private static final long BASE_COINS_PER_DAY = 110_000_000L;

    private JToggleButton penaltyToggleButton;
    private int penaltyDayThreshold = 0;
    private JTextField tfAcpCoinValue; // 1 ACP'nin coin değeri

    public ResultsTab(ClanDataManager dataManager, JFrame parentFrame) {
        this.dataManager = dataManager;
        this.parentFrame = parentFrame;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        String[] columns = {"Üye", "ACP", "Katılım", "Net Coins Payı", "ACP Etkisi", "Drop/Yan Drop Payı", "Toplam Pay"};
        tableModel = new DefaultTableModel(columns, 0);

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // Üst panel: Ceza sistemi butonu ve ACP değeri girişi
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // ACP Coin Değeri
        topPanel.add(new JLabel("1 ACP Coin Değeri:"));
        tfAcpCoinValue = new JTextField("3500", 8);
        topPanel.add(tfAcpCoinValue);

        // Ceza sistemi butonu
        penaltyToggleButton = new JToggleButton("Ceza Sistemi: Kapalı");
        penaltyToggleButton.setBackground(Color.RED);
        penaltyToggleButton.setOpaque(true);
        penaltyToggleButton.addActionListener(e -> {
            if (penaltyToggleButton.isSelected()) {
                penaltyToggleButton.setText("Ceza Sistemi: Açık");
                penaltyToggleButton.setBackground(Color.GREEN);
                String input = JOptionPane.showInputDialog(parentFrame,
                        "Ceza uygulanacak minimum katılım gün sayısını girin (örn. 3):",
                        "Ceza Sistemi", JOptionPane.QUESTION_MESSAGE);
                if (input != null) {
                    try {
                        penaltyDayThreshold = Integer.parseInt(input);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(parentFrame,
                                "Geçersiz sayı! Ceza sistemi devre dışı.",
                                "Hata", JOptionPane.ERROR_MESSAGE);
                        penaltyToggleButton.setSelected(false);
                        penaltyToggleButton.setText("Ceza Sistemi: Kapalı");
                        penaltyToggleButton.setBackground(Color.RED);
                        penaltyDayThreshold = 0;
                    }
                } else {
                    penaltyToggleButton.setSelected(false);
                    penaltyToggleButton.setText("Ceza Sistemi: Kapalı");
                    penaltyToggleButton.setBackground(Color.RED);
                    penaltyDayThreshold = 0;
                }
            } else {
                penaltyToggleButton.setText("Ceza Sistemi: Kapalı");
                penaltyToggleButton.setBackground(Color.RED);
                penaltyDayThreshold = 0;
            }
        });

        topPanel.add(penaltyToggleButton);

        JPanel buttonPanel = new JPanel();
        JButton calculateButton = new JButton("Hesapla");
        JButton exportButton = new JButton("CSV'ye Aktar");

        calculateButton.addActionListener(e -> calculateDistribution());
        exportButton.addActionListener(e -> exportToCSV());

        buttonPanel.add(calculateButton);
        buttonPanel.add(exportButton);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void calculateDistribution() {
        tableModel.setRowCount(0);

        // 1 ACP'nin coin değerini al
        long coinsPerAcp;
        try {
            coinsPerAcp = Long.parseLong(tfAcpCoinValue.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parentFrame, "Lütfen geçerli bir ACP coin değeri girin.", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        java.util.List<ClanMember> allMembers = dataManager.getData().getMembers();
        java.util.List<DungeonDay> days = dataManager.getData().getDungeonDays();

        if (allMembers.isEmpty() || days.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Önce üye ve gün ekleyin!");
            return;
        }

        // Katılım sayılarını hesapla (tüm üyeler için)
        Map<String, Integer> participationCount = new HashMap<>();
        for (ClanMember m : allMembers) {
            participationCount.put(m.getName(), 0);
        }
        for (DungeonDay day : days) {
            if (!day.isOpen()) continue;
            for (String p : day.getParticipants()) {
                participationCount.merge(p, 1, Integer::sum);
            }
        }

        // Katılan ve katılmayan üyeleri ayır
        java.util.List<ClanMember> activeMembers = new java.util.ArrayList<>();
        java.util.List<ClanMember> inactiveMembers = new java.util.ArrayList<>();
        for (ClanMember m : allMembers) {
            if (participationCount.get(m.getName()) > 0) {
                activeMembers.add(m);
            } else {
                inactiveMembers.add(m);
            }
        }

        if (activeMembers.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Hiç katılım sağlayan üye yok!");
            return;
        }

        int activeCount = activeMembers.size();

        // Toplam net coins
        long totalNetCoins = 0;
        int openDays = 0;
        for (DungeonDay day : days) {
            if (day.isOpen()) {
                totalNetCoins += BASE_COINS_PER_DAY;
                openDays++;
            }
        }

        // Net coins dağıtımı (sadece aktif üyelere, günlere göre)
        Map<String, Long> netCoinsShare = new HashMap<>();
        for (ClanMember m : activeMembers) {
            netCoinsShare.put(m.getName(), 0L);
        }
        long netRemainder = 0;
        for (DungeonDay day : days) {
            if (!day.isOpen()) continue;
            Set<String> participants = day.getParticipants();
            int pCount = participants.size();
            if (pCount == 0) continue;
            long perPerson = BASE_COINS_PER_DAY / pCount;
            long remainder = BASE_COINS_PER_DAY % pCount;
            netRemainder += remainder;
            for (String p : participants) {
                if (netCoinsShare.containsKey(p)) {
                    netCoinsShare.put(p, netCoinsShare.get(p) + perPerson);
                }
            }
        }
        if (netRemainder != 0 && !activeMembers.isEmpty()) {
            String first = activeMembers.get(0).getName();
            netCoinsShare.put(first, netCoinsShare.get(first) + netRemainder);
        }

        // Drop dağıtımı
        Map<String, Long> dropShareMap = new HashMap<>();
        for (ClanMember m : activeMembers) {
            dropShareMap.put(m.getName(), 0L);
        }
        long dropRemainder = 0;
        long totalDropCoins = 0;
        for (DungeonDay day : days) {
            if (!day.isOpen()) continue;
            long dayDrop = day.getDropCoins() + day.getSideDropCoins();
            totalDropCoins += dayDrop;
            if (dayDrop <= 0) continue;
            Set<String> participants = day.getParticipants();
            int pCount = participants.size();
            if (pCount == 0) continue;
            long perPerson = dayDrop / pCount;
            long remainder = dayDrop % pCount;
            dropRemainder += remainder;
            for (String p : participants) {
                if (dropShareMap.containsKey(p)) {
                    dropShareMap.put(p, dropShareMap.get(p) + perPerson);
                }
            }
        }
        if (dropRemainder != 0 && !activeMembers.isEmpty()) {
            String first = activeMembers.get(0).getName();
            dropShareMap.put(first, dropShareMap.get(first) + dropRemainder);
        }

        // ACP etkisi sadece aktif üyeler için (kullanıcının girdiği coinsPerAcp ile)
        Map<String, Long> acpEffectMap = new HashMap<>();
        long totalAcpCoins = 0;
        for (ClanMember m : activeMembers) {
            totalAcpCoins += m.getTotalAcp() * coinsPerAcp;
        }
        long avgAcp = totalAcpCoins / activeCount;
        for (ClanMember m : activeMembers) {
            long memberAcp = m.getTotalAcp() * coinsPerAcp;
            acpEffectMap.put(m.getName(), memberAcp - avgAcp);
        }

        // Normal toplam paylar (aktif üyeler)
        Map<String, Long> normalPay = new HashMap<>();
        for (ClanMember m : activeMembers) {
            String name = m.getName();
            long net = netCoinsShare.get(name);
            long drop = dropShareMap.get(name);
            long acp = acpEffectMap.get(name);
            normalPay.put(name, net + drop + acp);
        }

        // Ceza sistemi uygulama (aktif üyeler içinden)
        boolean penaltyActive = penaltyToggleButton.isSelected() && penaltyDayThreshold > 0;
        if (penaltyActive) {
            java.util.List<String> penalized = new java.util.ArrayList<>();
            for (ClanMember m : activeMembers) {
                if (participationCount.get(m.getName()) < penaltyDayThreshold) {
                    penalized.add(m.getName());
                }
            }
            if (!penalized.isEmpty()) {
                long totalPenalty = 0;
                for (String name : penalized) {
                    totalPenalty += normalPay.get(name);
                }
                java.util.List<String> nonPenalized = new java.util.ArrayList<>();
                for (ClanMember m : activeMembers) {
                    if (!penalized.contains(m.getName())) {
                        nonPenalized.add(m.getName());
                    }
                }
                if (!nonPenalized.isEmpty()) {
                    long extra = totalPenalty / nonPenalized.size();
                    long extraRemainder = totalPenalty % nonPenalized.size();
                    for (String name : penalized) {
                        normalPay.put(name, 0L);
                    }
                    for (int i = 0; i < nonPenalized.size(); i++) {
                        String name = nonPenalized.get(i);
                        long add = extra + (i == 0 ? extraRemainder : 0);
                        normalPay.put(name, normalPay.get(name) + add);
                    }
                }
            }
        }

        // Tüm üyeler için tablo satırlarını oluştur
        long totalDistributed = 0;
        long totalDropDistributed = 0;
        for (ClanMember m : allMembers) {
            String name = m.getName();
            int part = participationCount.get(name);
            long net, drop, acp, pay;
            if (part == 0) {
                net = 0; drop = 0; acp = 0; pay = 0;
            } else {
                net = netCoinsShare.get(name);
                drop = dropShareMap.get(name);
                acp = acpEffectMap.get(name);
                pay = normalPay.get(name);
            }
            totalDistributed += pay;
            totalDropDistributed += drop;

            Object[] row = {
                    name,
                    m.getTotalAcp(),
                    part,
                    formatNumber(net),
                    formatNumber(acp),
                    formatNumber(drop),
                    formatNumber(pay)
            };
            tableModel.addRow(row);
        }

        // Sonuç mesajı
        StringBuilder msg = new StringBuilder();
        msg.append("Hesaplama Tamamlandı!\n\n");
        msg.append("Açık Gün Sayısı: ").append(openDays).append("\n");
        msg.append("Toplam Net Coins: ").append(formatNumber(totalNetCoins)).append("\n");
        msg.append("Toplam Drop/Yan Drop: ").append(formatNumber(totalDropCoins)).append("\n");
        msg.append("Toplam ACP Coins Değeri (aktif üyeler): ").append(formatNumber(totalAcpCoins)).append("\n");
        msg.append("Dağıtılan Toplam: ").append(formatNumber(totalDistributed)).append("\n");

        long expected = totalNetCoins + totalDropCoins;
        long diff = totalDistributed - expected;
        if (Math.abs(diff) > 1000) {
            msg.append("\n⚠ Hesaplama farkı: ").append(formatNumber(diff));
            msg.append(" (Bölme işleminden kaynaklanan yuvarlama hatası)");
        } else {
            msg.append("\n✓ Hesaplama doğru!");
        }
        if (penaltyActive) {
            msg.append("\n\nCeza Sistemi Aktif (eşik: ").append(penaltyDayThreshold).append(" gün)");
        } else {
            msg.append("\n\nCeza Sistemi Pasif");
        }
        msg.append("\nKullanılan 1 ACP Coin Değeri: ").append(coinsPerAcp);

        JOptionPane.showMessageDialog(parentFrame, msg.toString(), "Sonuç", JOptionPane.INFORMATION_MESSAGE);
    }

    private String formatNumber(long number) {
        if (number >= 1_000_000_000) return String.format("%.2fB", number/1_000_000_000.0);
        if (number >= 1_000_000) return String.format("%.2fM", number/1_000_000.0);
        if (number >= 1_000) return String.format("%.1fK", number/1_000.0);
        return String.valueOf(number);
    }

    private void exportToCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parentFrame, "Önce hesaplama yapın!");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("CSV Dosyasını Kaydet");
        fc.setSelectedFile(new File("clan_dagilimi.csv"));

        if (fc.showSaveDialog(parentFrame) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            String path = file.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".csv")) path += ".csv";

            try (FileOutputStream fos = new FileOutputStream(path);
                 OutputStreamWriter osw = new OutputStreamWriter(fos, "UTF-8");
                 BufferedWriter w = new BufferedWriter(osw)) {

                fos.write(0xEF); fos.write(0xBB); fos.write(0xBF); // BOM

                // Ceza bilgisi ve ACP değeri
                w.write("Ceza Sistemi;" + (penaltyToggleButton.isSelected() ? "Aktif" : "Deaktif") +
                        ";" + (penaltyDayThreshold > 0 ? "Eşik:" + penaltyDayThreshold : "") +
                        ";1 ACP Coin Değeri;" + tfAcpCoinValue.getText() + "\n");
                w.write("Üye;ACP;Katılım;Net Coins Payı;ACP Etkisi;Drop/Yan Drop Payı;Toplam Pay\n");

                for (int r = 0; r < tableModel.getRowCount(); r++) {
                    StringBuilder line = new StringBuilder();
                    for (int c = 0; c < 7; c++) {
                        Object val = tableModel.getValueAt(r, c);
                        if (c == 0) line.append("\"").append(val).append("\"");
                        else if (c >= 3) { // sayısal sütunlar
                            long num = parseFormattedNumber(val.toString());
                            line.append(num);
                        } else {
                            line.append(val.toString());
                        }
                        if (c < 6) line.append(";");
                    }
                    w.write(line.toString());
                    w.newLine();
                }

                JOptionPane.showMessageDialog(parentFrame, "CSV kaydedildi: " + path);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parentFrame, "Hata: " + e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private long parseFormattedNumber(String s) {
        if (s == null || s.trim().isEmpty()) return 0;
        try {
            s = s.replace(",", ".").replace(" ", "");
            if (s.endsWith("B") || s.endsWith("b"))
                return (long)(Double.parseDouble(s.substring(0, s.length()-1)) * 1_000_000_000);
            if (s.endsWith("M") || s.endsWith("m"))
                return (long)(Double.parseDouble(s.substring(0, s.length()-1)) * 1_000_000);
            if (s.endsWith("K") || s.endsWith("k"))
                return (long)(Double.parseDouble(s.substring(0, s.length()-1)) * 1_000);
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}