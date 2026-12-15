package view;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.UserProfile;

public class StatsPanel extends JPanel {

    public static final int MAX_ROWS = 5;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel ownRankLabel;
    private JButton backBtn;

    public StatsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(225, 240, 255));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("En İyi 5 Temizlikçi", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(40, 80, 160));
        add(title, BorderLayout.NORTH);

        String[] columns = {"#", "Oyuncu", "En iyi puan", "En uzak park", "Kazanımlar", "Toplam atık"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 18));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 16));
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        add(new JScrollPane(table), BorderLayout.CENTER);

        ownRankLabel = new JLabel(" ", SwingConstants.CENTER);
        ownRankLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        ownRankLabel.setForeground(new Color(200, 90, 20));

        backBtn = new JButton("Menüye dön");
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 24));
        backBtn.setFocusPainted(false);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRow.setOpaque(false);
        btnRow.add(backBtn);

        JPanel south = new JPanel(new GridLayout(2, 1, 0, 5));
        south.setOpaque(false);
        south.add(ownRankLabel);
        south.add(btnRow);
        add(south, BorderLayout.SOUTH);
    }

    public void refreshStats(ArrayList<UserProfile> profiles, String activeUsername) {
        ArrayList<UserProfile> sorted = new ArrayList<>();
        if (profiles != null) {
            sorted.addAll(profiles);
        }

        sorted.sort((a, b) -> {
            if (a.getBestScore() != b.getBestScore()) {
                return Integer.compare(b.getBestScore(), a.getBestScore());
            }
            if (a.getHighestPark() != b.getHighestPark()) {
                return Integer.compare(b.getHighestPark(), a.getHighestPark());
            }
            return Integer.compare(b.getTotalRecycled(), a.getTotalRecycled());
        });

        tableModel.setRowCount(0);
        int rows = Math.min(MAX_ROWS, sorted.size());
        for (int i = 0; i < rows; i++) {
            UserProfile p = sorted.get(i);
            String rank = (i < 3) ? (i + 1) + " ★" : "" + (i + 1);
            tableModel.addRow(new Object[]{
                rank,
                p.getUsername(),
                p.getBestScore(),
                p.getHighestPark(),
                p.getSkillCount() + "/" + UserProfile.SKILL_COUNT,
                p.getTotalRecycled()
            });
        }

        ownRankLabel.setText(" ");
        if (activeUsername != null) {
            for (int i = 0; i < sorted.size(); i++) {
                if (sorted.get(i).getUsername().equalsIgnoreCase(activeUsername)) {
                    if (i >= MAX_ROWS) {
                        ownRankLabel.setText("Senin sıran: " + (i + 1) + ".");
                    }
                    break;
                }
            }
        }
    }

    public void addBackListener(ActionListener l) {
        backBtn.addActionListener(l);
    }
}
