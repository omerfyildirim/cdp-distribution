package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public class MembersTab extends JPanel {
    private ClanDataManager dataManager;
    private JFrame parentFrame;
    private DefaultTableModel tableModel;
    private JTable table;

    public MembersTab(ClanDataManager dataManager, JFrame parentFrame) {
        this.dataManager = dataManager;
        this.parentFrame = parentFrame;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        String[] columns = {"İsim", "Toplam ACP"};
        tableModel = new DefaultTableModel(columns, 0);

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);

        loadMembers();

        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Yeni Üye Ekle");
        JButton editButton = new JButton("Seçili Üyeyi Düzenle");
        JButton deleteButton = new JButton("Seçili Üyeleri Sil");
        JButton refreshButton = new JButton("Yenile");

        addButton.addActionListener(e -> addMember());
        editButton.addActionListener(e -> editMember());
        deleteButton.addActionListener(e -> deleteMember());
        refreshButton.addActionListener(e -> loadMembers());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadMembers() {
        tableModel.setRowCount(0);
        for (ClanMember member : dataManager.getData().getMembers()) {
            Object[] row = {
                    member.getName(),
                    member.getTotalAcp()
            };
            tableModel.addRow(row);
        }
    }

    private void addMember() {
        JTextField nameField = new JTextField();
        JTextField acpField = new JTextField();

        Object[] message = {
                "İsim:", nameField,
                "Toplam ACP:", acpField
        };

        int option = JOptionPane.showConfirmDialog(parentFrame, message,
                "Yeni Üye Ekle", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    ClanMember member = new ClanMember();
                    member.setName(name);
                    member.setTotalAcp(Integer.parseInt(acpField.getText()));

                    dataManager.getData().getMembers().add(member);
                    dataManager.saveData();
                    loadMembers();
                } else {
                    JOptionPane.showMessageDialog(parentFrame, "İsim boş olamaz!");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parentFrame, "Geçersiz ACP değeri!");
            }
        }
    }

    private void editMember() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(parentFrame, "Lütfen düzenlemek istediğiniz üyeyi seçin!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        ClanMember member = dataManager.getData().getMembers().get(modelRow);

        JTextField nameField = new JTextField(member.getName());
        JTextField acpField = new JTextField(String.valueOf(member.getTotalAcp()));

        Object[] message = {
                "İsim:", nameField,
                "Toplam ACP:", acpField
        };

        int option = JOptionPane.showConfirmDialog(parentFrame, message,
                "Üye Düzenle", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    member.setName(name);
                    member.setTotalAcp(Integer.parseInt(acpField.getText()));

                    dataManager.saveData();
                    loadMembers();
                } else {
                    JOptionPane.showMessageDialog(parentFrame, "İsim boş olamaz!");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parentFrame, "Geçersiz ACP değeri!");
            }
        }
    }

    private void deleteMember() {
        int[] selectedRows = table.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(parentFrame, "Lütfen silmek istediğiniz üyeleri seçin!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Seçili " + selectedRows.length + " üyeyi silmek istediğinize emin misiniz?",
                "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            java.util.List<ClanMember> members = dataManager.getData().getMembers();
            for (int i = selectedRows.length - 1; i >= 0; i--) {
                int modelRow = table.convertRowIndexToModel(selectedRows[i]);
                members.remove(modelRow);
            }
            dataManager.saveData();
            loadMembers();
        }
    }
}