package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class DungeonDaysTab extends JPanel {
    private ClanDataManager dataManager;
    private JFrame parentFrame;
    private DefaultTableModel tableModel;
    private JTable table;
    private static final long BASE_COINS = 110_000_000L;

    public DungeonDaysTab(ClanDataManager dataManager, JFrame parentFrame) {
        this.dataManager = dataManager;
        this.parentFrame = parentFrame;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        String[] columns = {"Tarih", "Açık", "Net Coins", "Drop", "Yan Drop", "Katılımcılar"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 1) return Boolean.class;
                return String.class;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);

        loadDays();

        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Yeni Gün Ekle");
        JButton editButton = new JButton("Seçili Günü Düzenle");
        JButton deleteButton = new JButton("Seçili Günleri Sil");
        JButton saveButton = new JButton("Kaydet");

        addButton.addActionListener(e -> addDay());
        editButton.addActionListener(e -> editDay());
        deleteButton.addActionListener(e -> deleteDay());
        saveButton.addActionListener(e -> saveData());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(saveButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadDays() {
        tableModel.setRowCount(0);
        for (DungeonDay day : dataManager.getData().getDungeonDays()) {
            Object[] row = {
                    day.getDate(),
                    day.isOpen(),
                    formatNumber(day.getNetCoins()),
                    formatNumber(day.getDropCoins()),
                    formatNumber(day.getSideDropCoins()),
                    day.getParticipants().size() + " kişi"
            };
            tableModel.addRow(row);
        }
    }

    private String formatNumber(long number) {
        if (number >= 1_000_000_000) return String.format("%.1fB", number/1_000_000_000.0);
        if (number >= 1_000_000) return String.format("%.1fM", number/1_000_000.0);
        if (number >= 1_000) return String.format("%.1fK", number/1_000.0);
        return String.valueOf(number);
    }

    private void addDay() {
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        JCheckBox openCheck = new JCheckBox("Açık", true);
        JTextField netCoinsField = new JTextField(String.valueOf(BASE_COINS));
        JTextField dropField = new JTextField("0");
        JTextField sideDropField = new JTextField("0");

        Object[] message = {
                "Tarih (YYYY-MM-DD):", dateField,
                openCheck,
                "Net Coins:", netCoinsField,
                "Drop Coins:", dropField,
                "Yan Drop Coins:", sideDropField
        };

        int option = JOptionPane.showConfirmDialog(parentFrame, message,
                "Yeni Gün Ekle", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                DungeonDay day = new DungeonDay();
                day.setDate(dateField.getText());
                day.setOpen(openCheck.isSelected());
                day.setNetCoins(Long.parseLong(netCoinsField.getText()));
                day.setDropCoins(Long.parseLong(dropField.getText()));
                day.setSideDropCoins(Long.parseLong(sideDropField.getText()));

                Set<String> participants = selectParticipants(new HashSet<>());
                if (participants == null) {
                    JOptionPane.showMessageDialog(parentFrame, "Katılımcı seçimi iptal edildi.");
                    return;
                }
                day.setParticipants(participants);

                dataManager.getData().getDungeonDays().add(day);
                loadDays();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parentFrame, "Geçersiz coins değeri!");
            }
        }
    }

    private Set<String> selectParticipants(Set<String> currentParticipants) {
        java.util.List<ClanMember> members = dataManager.getData().getMembers();
        if (members.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Önce Clan üyesi ekleyin!");
            return new HashSet<>();
        }

        ParticipantSelectionDialog dialog = new ParticipantSelectionDialog(parentFrame, members, currentParticipants);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            return dialog.getSelectedParticipants();
        } else {
            return null;
        }
    }

    private void editDay() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(parentFrame, "Lütfen düzenlemek istediğiniz günü seçin!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        DungeonDay day = dataManager.getData().getDungeonDays().get(modelRow);

        JTextField dateField = new JTextField(day.getDate());
        JCheckBox openCheck = new JCheckBox("Açık", day.isOpen());
        JTextField netCoinsField = new JTextField(String.valueOf(day.getNetCoins()));
        JTextField dropField = new JTextField(String.valueOf(day.getDropCoins()));
        JTextField sideDropField = new JTextField(String.valueOf(day.getSideDropCoins()));

        Object[] message = {
                "Tarih (YYYY-MM-DD):", dateField,
                openCheck,
                "Net Coins:", netCoinsField,
                "Drop Coins:", dropField,
                "Yan Drop Coins:", sideDropField
        };

        int option = JOptionPane.showConfirmDialog(parentFrame, message,
                "Gün Düzenle", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                day.setDate(dateField.getText());
                day.setOpen(openCheck.isSelected());
                day.setNetCoins(Long.parseLong(netCoinsField.getText()));
                day.setDropCoins(Long.parseLong(dropField.getText()));
                day.setSideDropCoins(Long.parseLong(sideDropField.getText()));

                int editParticipants = JOptionPane.showConfirmDialog(parentFrame,
                        "Katılımcıları da düzenlemek ister misiniz?", "Katılımcı Düzenleme",
                        JOptionPane.YES_NO_OPTION);

                if (editParticipants == JOptionPane.YES_OPTION) {
                    Set<String> participants = selectParticipants(day.getParticipants());
                    if (participants != null) {
                        day.setParticipants(participants);
                    }
                }

                loadDays();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parentFrame, "Geçersiz coins değeri!");
            }
        }
    }

    private void deleteDay() {
        int[] selectedRows = table.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(parentFrame, "Lütfen silmek istediğiniz günleri seçin!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Seçili " + selectedRows.length + " günü silmek istediğinize emin misiniz?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            java.util.List<DungeonDay> days = dataManager.getData().getDungeonDays();
            // Tersten sil
            for (int i = selectedRows.length - 1; i >= 0; i--) {
                int modelRow = table.convertRowIndexToModel(selectedRows[i]);
                days.remove(modelRow);
            }
            loadDays();
            dataManager.saveData();
        }
    }

    private void saveData() {
        dataManager.saveData();
        JOptionPane.showMessageDialog(parentFrame, "Kaydedildi!");
    }

    // Katılımcı seçim dialog sınıfı (güncellendi)
    private class ParticipantSelectionDialog extends JDialog {
        private Set<String> selectedParticipants = new HashSet<>();
        private boolean confirmed = false;

        public ParticipantSelectionDialog(JFrame parent, java.util.List<ClanMember> members, Set<String> currentParticipants) {
            super(parent, "Katılımcıları Seç", true);
            setLayout(new BorderLayout());
            setSize(350, 450);
            setLocationRelativeTo(parent);

            JPanel mainPanel = new JPanel(new BorderLayout());

            JPanel participantPanel = new JPanel(new GridLayout(0, 1, 5, 5));
            participantPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            Map<String, JCheckBox> checkBoxes = new HashMap<>();
            for (ClanMember member : members) {
                boolean isSelected = currentParticipants.contains(member.getName());
                JCheckBox checkBox = new JCheckBox(member.getName(), isSelected);
                checkBoxes.put(member.getName(), checkBox);
                participantPanel.add(checkBox);
            }

            JScrollPane scrollPane = new JScrollPane(participantPanel);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

            JButton selectAllButton = new JButton("Hepsini Seç");
            JButton deselectAllButton = new JButton("Hiçbirini Seçme");
            JButton okButton = new JButton("Tamam");
            JButton cancelButton = new JButton("İptal");

            selectAllButton.addActionListener(e -> {
                for (JCheckBox cb : checkBoxes.values()) {
                    cb.setSelected(true);
                }
            });

            deselectAllButton.addActionListener(e -> {
                for (JCheckBox cb : checkBoxes.values()) {
                    cb.setSelected(false);
                }
            });

            okButton.addActionListener(e -> {
                selectedParticipants.clear();
                for (Map.Entry<String, JCheckBox> entry : checkBoxes.entrySet()) {
                    if (entry.getValue().isSelected()) {
                        selectedParticipants.add(entry.getKey());
                    }
                }
                confirmed = true;
                dispose();
            });

            cancelButton.addActionListener(e -> {
                confirmed = false;
                dispose();
            });

            buttonPanel.add(selectAllButton);
            buttonPanel.add(deselectAllButton);
            buttonPanel.add(okButton);
            buttonPanel.add(cancelButton);

            mainPanel.add(scrollPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            add(mainPanel);
            getRootPane().setDefaultButton(okButton);
        }

        public Set<String> getSelectedParticipants() {
            return selectedParticipants;
        }

        public boolean isConfirmed() {
            return confirmed;
        }
    }
}