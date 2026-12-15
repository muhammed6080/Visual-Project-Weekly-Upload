package view;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.util.ArrayList;
import javax.swing.*;

public class MenuPanel extends JPanel {
    public static final String PLACEHOLDER = "— Kayıtlı oyuncu seç —";

    private JTextField usernameField;
    private JComboBox<String> existingUsersBox;
    private JButton startBtn;
    private JButton statsBtn;
    private JButton exitBtn;
    private JLabel feedbackLabel;

    public MenuPanel() {
        Color bg = new Color(200, 235, 200);
        Font bigFont = new Font("SansSerif", Font.BOLD, 24);

        setLayout(new BorderLayout(10, 10));
        setBackground(bg);
        setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JLabel title = new JLabel("Parkı Temizle!", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 40));
        title.setForeground(new Color(30, 110, 50));
        JLabel subtitle = new JLabel("Topla, işlemi kur, geri dönüştür", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 24));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);
        add(titlePanel, BorderLayout.NORTH);

        JLabel nameLabel = new JLabel("Adın:");
        nameLabel.setFont(bigFont);
        usernameField = new JTextField(12);
        usernameField.setFont(bigFont);

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        nameRow.setOpaque(false);
        nameRow.add(nameLabel);
        nameRow.add(usernameField);

        existingUsersBox = new JComboBox<>();
        existingUsersBox.setFont(new Font("SansSerif", Font.PLAIN, 22));
        existingUsersBox.setPreferredSize(new Dimension(340, 40));
        existingUsersBox.addItem(PLACEHOLDER);
        existingUsersBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = (String) e.getItem();
                if (!PLACEHOLDER.equals(selected)) {
                    usernameField.setText(selected);
                }
            }
        });

        JPanel comboRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        comboRow.setOpaque(false);
        comboRow.add(existingUsersBox);

        feedbackLabel = new JLabel(" ", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        feedbackLabel.setForeground(new Color(200, 90, 20));

        JPanel center = new JPanel(new GridLayout(3, 1, 0, 10));
        center.setOpaque(false);
        center.add(nameRow);
        center.add(comboRow);
        center.add(feedbackLabel);
        add(center, BorderLayout.CENTER);

        startBtn = makeButton("Başla", new Color(70, 170, 80), bigFont);
        statsBtn = makeButton("Skorlar", new Color(65, 130, 235), bigFont);
        exitBtn = makeButton("Çıkış", new Color(200, 80, 70), bigFont);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 20, 0));
        buttons.setOpaque(false);
        buttons.add(startBtn);
        buttons.add(statsBtn);
        buttons.add(exitBtn);
        add(buttons, BorderLayout.SOUTH);

        usernameField.addActionListener(e -> startBtn.doClick());
    }

    private JButton makeButton(String text, Color color, Font font) {
        JButton b = new JButton(text);
        b.setFont(font);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(160, 60));
        return b;
    }

    public String getEnteredUsername() {
        return usernameField.getText().trim();
    }

    public void setExistingUsers(ArrayList<String> usernames) {
        existingUsersBox.removeAllItems();
        existingUsersBox.addItem(PLACEHOLDER);
        if (usernames != null) {
            for (String name : usernames) {
                existingUsersBox.addItem(name);
            }
        }
        existingUsersBox.setSelectedIndex(0);
    }

    public void showFeedback(String message) {
        feedbackLabel.setText(message);
    }

    public void addStartListener(ActionListener l) {
        startBtn.addActionListener(l);
    }

    public void addStatsListener(ActionListener l) {
        statsBtn.addActionListener(l);
    }

    public void addExitListener(ActionListener l) {
        exitBtn.addActionListener(l);
    }
}
