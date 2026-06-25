package ui.gui.dialog;

import model.Student;
import util.InputValidator;

import javax.swing.*;
import java.awt.*;

/**
 * 添加/编辑学生的模态对话框。
 */
public class StudentDialog extends JDialog {
    private JTextField idField;
    private JTextField nameField;
    private JTextField classField;

    private boolean confirmed = false;
    private Student result;

    /**
     * 添加模式。
     */
    public StudentDialog(JFrame parent) {
        super(parent, "添加学生", true);
        initUI(null);
    }

    /**
     * 编辑模式，预填现有数据。
     */
    public StudentDialog(JFrame parent, Student existing) {
        super(parent, "编辑学生信息", true);
        initUI(existing);
    }

    private void initUI(Student existing) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 学号
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0;
        add(new JLabel("学号："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        idField = new JTextField(20);
        add(idField, gbc);

        // 姓名
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        add(new JLabel("姓名："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        nameField = new JTextField(20);
        add(nameField, gbc);

        // 班级
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        add(new JLabel("班级："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        classField = new JTextField(20);
        add(classField, gbc);

        // 按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmBtn = new JButton("确定");
        JButton cancelBtn = new JButton("取消");

        confirmBtn.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                result = new Student(idField.getText().trim(),
                        nameField.getText().trim(),
                        classField.getText().trim());
                dispose();
            }
        });

        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.EAST;
        add(buttonPanel, gbc);

        // 编辑模式：预填数据，学号不可修改
        if (existing != null) {
            idField.setText(existing.getId());
            idField.setEditable(false);
            idField.setBackground(UIManager.getColor("TextField.inactiveBackground"));
            nameField.setText(existing.getName());
            classField.setText(existing.getClassName());
        }

        pack();
        setResizable(true);
        setLocationRelativeTo(getParent());
        // 初始焦点
        if (existing != null) {
            nameField.requestFocusInWindow();
        } else {
            idField.requestFocusInWindow();
        }
    }

    private boolean validateInput() {
        String id = idField.getText().trim();
        if (!InputValidator.isValidId(id)) {
            JOptionPane.showMessageDialog(this,
                    "学号不能为空，只能包含字母、数字和连字符。",
                    "输入错误", JOptionPane.ERROR_MESSAGE);
            idField.requestFocusInWindow();
            return false;
        }

        String name = nameField.getText().trim();
        if (!InputValidator.isNonEmpty(name)) {
            JOptionPane.showMessageDialog(this,
                    "姓名不能为空。",
                    "输入错误", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocusInWindow();
            return false;
        }

        String className = classField.getText().trim();
        if (!InputValidator.isNonEmpty(className)) {
            JOptionPane.showMessageDialog(this,
                    "班级不能为空。",
                    "输入错误", JOptionPane.ERROR_MESSAGE);
            classField.requestFocusInWindow();
            return false;
        }

        return true;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Student getResult() {
        return result;
    }
}
