package ui.gui.dialog;

import util.InputValidator;

import javax.swing.*;
import java.awt.*;

/**
 * 添加/编辑成绩的模态对话框。
 */
public class GradeDialog extends JDialog {
    private JTextField courseField;
    private JTextField scoreField;

    private boolean confirmed = false;
    private String courseName;
    private double score;

    /**
     * 添加模式。
     */
    public GradeDialog(JFrame parent) {
        super(parent, "录入成绩", true);
        initUI(null, 0.0);
    }

    /**
     * 编辑模式，预填现有数据。
     */
    public GradeDialog(JFrame parent, String course, double currentScore) {
        super(parent, "修改成绩", true);
        initUI(course, currentScore);
    }

    private void initUI(String existingCourse, double existingScore) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 课程名称
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0;
        add(new JLabel("课程名称："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        courseField = new JTextField(20);
        add(courseField, gbc);

        // 分数
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        add(new JLabel("分数 (0-100)："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        scoreField = new JTextField(10);
        add(scoreField, gbc);

        // 按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmBtn = new JButton("确定");
        JButton cancelBtn = new JButton("取消");

        confirmBtn.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                courseName = courseField.getText().trim();
                score = Double.parseDouble(scoreField.getText().trim());
                dispose();
            }
        });

        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        add(buttonPanel, gbc);

        // 编辑模式：预填数据，课程名不可修改
        if (existingCourse != null) {
            courseField.setText(existingCourse);
            courseField.setEditable(false);
            courseField.setBackground(UIManager.getColor("TextField.inactiveBackground"));
            scoreField.setText(String.valueOf(existingScore));
        }

        pack();
        setResizable(true);
        setLocationRelativeTo(getParent());
        scoreField.requestFocusInWindow();
    }

    private boolean validateInput() {
        String course = courseField.getText().trim();
        if (!InputValidator.isNonEmpty(course)) {
            JOptionPane.showMessageDialog(this,
                    "课程名称不能为空。",
                    "输入错误", JOptionPane.ERROR_MESSAGE);
            courseField.requestFocusInWindow();
            return false;
        }

        String scoreStr = scoreField.getText().trim();
        if (!InputValidator.isValidScore(scoreStr)) {
            JOptionPane.showMessageDialog(this,
                    "分数必须为 0-100 之间的数字。",
                    "输入错误", JOptionPane.ERROR_MESSAGE);
            scoreField.requestFocusInWindow();
            return false;
        }

        return true;
    }

    public boolean isConfirmed() { return confirmed; }
    public String getCourseName() { return courseName; }
    public double getScore() { return score; }
}
