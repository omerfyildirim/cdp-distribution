package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.DecimalFormat;

public class ACPHesaplamaTab extends JPanel {
    private JTextField tf10000RiseCashTL;
    private JTextField tfEsyaACP;
    private JTextField tfGoldBarTL;
    private JTextField tfEsyaRiseCash;
    private JTextField tf1RiseCashTL;
    private JTextField tfEsyaTL;
    private JTextField tfEsyaCoin;
    private JTextField tfHesaplananACP;

    private static final DecimalFormat DF = new DecimalFormat("#.####");
    private static final DecimalFormat DF_COIN = new DecimalFormat("#,###");

    public ACPHesaplamaTab() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Ana panel
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // 10000 Rise Cash TL Değeri
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel("10000 Rise Cash TL Değeri:"), gbc);
        gbc.gridx = 1;
        tf10000RiseCashTL = new JTextField(15);
        panel.add(tf10000RiseCashTL, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Eşya ACP Değeri:"), gbc);
        gbc.gridx = 1;
        tfEsyaACP = new JTextField(15);
        panel.add(tfEsyaACP, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Gold Bar TL Değeri:"), gbc);
        gbc.gridx = 1;
        tfGoldBarTL = new JTextField(15);
        panel.add(tfGoldBarTL, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Eşya Rise Cash Değeri:"), gbc);
        gbc.gridx = 1;
        tfEsyaRiseCash = new JTextField(15);
        panel.add(tfEsyaRiseCash, gbc);

        // Hesaplanan alanlar (pasif)
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("1 Rise Cash TL Değeri:"), gbc);
        gbc.gridx = 1;
        tf1RiseCashTL = new JTextField(15);
        tf1RiseCashTL.setEditable(false);
        tf1RiseCashTL.setBackground(Color.LIGHT_GRAY);
        panel.add(tf1RiseCashTL, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Eşya TL Değeri:"), gbc);
        gbc.gridx = 1;
        tfEsyaTL = new JTextField(15);
        tfEsyaTL.setEditable(false);
        tfEsyaTL.setBackground(Color.LIGHT_GRAY);
        panel.add(tfEsyaTL, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Eşya Coin Değeri:"), gbc);
        gbc.gridx = 1;
        tfEsyaCoin = new JTextField(15);
        tfEsyaCoin.setEditable(false);
        tfEsyaCoin.setBackground(Color.LIGHT_GRAY);
        panel.add(tfEsyaCoin, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Hesaplanan ACP Coins Miktarı:"), gbc);
        gbc.gridx = 1;
        tfHesaplananACP = new JTextField(15);
        tfHesaplananACP.setEditable(false);
        tfHesaplananACP.setBackground(Color.LIGHT_GRAY);
        panel.add(tfHesaplananACP, gbc);

        // Buton
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnHesapla = new JButton("Hesapla");
        btnHesapla.addActionListener(this::hesapla);
        panel.add(btnHesapla, gbc);

        add(panel, BorderLayout.NORTH);
    }

    private void hesapla(ActionEvent e) {
        try {
            double riseCash10000 = Double.parseDouble(tf10000RiseCashTL.getText().trim());
            double esyaACP = Double.parseDouble(tfEsyaACP.getText().trim());
            double goldBarTL = Double.parseDouble(tfGoldBarTL.getText().trim());
            double esyaRiseCash = Double.parseDouble(tfEsyaRiseCash.getText().trim());

            // 1 Rise Cash TL
            double oneRiseCashTL = riseCash10000 / 10000.0;
            tf1RiseCashTL.setText(DF.format(oneRiseCashTL));

            // Eşyanın TL değeri (Rise Cash üzerinden)
            double esyaTL = esyaRiseCash * oneRiseCashTL;
            tfEsyaTL.setText(DF.format(esyaTL));

            // Eşyanın coin değeri: (esyaTL / goldBarTL) * 100_000_000
            double goldBarCount = esyaTL / goldBarTL;
            double esyaCoin = goldBarCount * 100_000_000;
            tfEsyaCoin.setText(DF_COIN.format(esyaCoin));

            // 1 ACP'nin coin değeri
            double acpCoin = esyaCoin / esyaACP;
            tfHesaplananACP.setText(DF_COIN.format(acpCoin));

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları sayısal olarak doldurun.", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // İsteğe bağlı: Hesaplanan değeri döndüren metod
    public double getHesaplananACP() {
        try {
            return Double.parseDouble(tfHesaplananACP.getText().replace(",", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}