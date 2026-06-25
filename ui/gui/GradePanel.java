package ui.gui;

import model.GradeEntry;
import model.Student;
import service.GradeService;
import service.StudentService;
import ui.gui.dialog.GradeDialog;
import ui.gui.tablemodel.GradeTableModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * 成绩管理面板。学生选择器 + 成绩表格 + 增删改 + 平均分显示。
 */
public class GradePanel extends JPanel {
    private final StudentService studentService;
    private final GradeService gradeService;

    private JComboBox<Student> studentCombo;
    private JTable table;
    private GradeTableModel tableModel;
    private JLabel avgLabel;
    private JButton editBtn;
    private JButton deleteBtn;

    public GradePanel(StudentService studentService, GradeService gradeService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
        setLayout(new BorderLayout());
        initTable();     // 先创建 tableModel，不加载数据
        initToolbar();   // 再创建 studentCombo，最后触发 refreshStudentList → loadGrades
    }

    private void initToolbar() {
        JPanel northPanel = new JPanel(new BorderLayout(6, 4));
        northPanel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        // 学生选择器
        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        selectorPanel.add(new JLabel("选择学生："));

        studentCombo = new JComboBox<>();
        studentCombo.setPrototypeDisplayValue(new Student("9999999999", "长长长长长长长", "长长长长长长长长长"));
        selectorPanel.add(studentCombo);

        // 操作按钮
        JButton addBtn = new JButton("添加成绩");
        addBtn.addActionListener(e -> doAddGrade());
        selectorPanel.add(addBtn);

        editBtn = new JButton("编辑成绩");
        editBtn.setEnabled(false);
        editBtn.addActionListener(e -> doEditGrade());
        selectorPanel.add(editBtn);

        deleteBtn = new JButton("删除成绩");
        deleteBtn.setEnabled(false);
        deleteBtn.addActionListener(e -> doDeleteGrade());
        selectorPanel.add(deleteBtn);

        northPanel.add(selectorPanel, BorderLayout.CENTER);

        // 平均分标签
        avgLabel = new JLabel("平均分: --");
        avgLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 0));
        northPanel.add(avgLabel, BorderLayout.EAST);

        add(northPanel, BorderLayout.NORTH);

        // 初始加载学生列表（在所有组件创建完成后）
        refreshStudentList();

        // 监听学生切换（仅在用户手动选择时触发）
        studentCombo.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                loadGrades();
            }
        });
    }

    private void initTable() {
        tableModel = new GradeTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // 列宽初始值
        table.getColumnModel().getColumn(0).setPreferredWidth(250);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);

        // 选择行时启用/禁用按钮
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() >= 0;
                editBtn.setEnabled(selected);
                deleteBtn.setEnabled(selected);
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * 加载选中学生的成绩。
     */
    private void loadGrades() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            tableModel.clear();
            avgLabel.setText("平均分: --");
            return;
        }

        try {
            List<GradeEntry> grades = gradeService.getGrades(selected.getId());
            tableModel.setGrades(grades);
            double avg = gradeService.getAverage(selected.getId());
            if (grades.isEmpty()) {
                avgLabel.setText("平均分: -- (无成绩)");
            } else {
                avgLabel.setText(String.format("平均分: %.2f (共 %d 门课程)", avg, grades.size()));
            }
        } catch (Exception e) {
            tableModel.clear();
            avgLabel.setText("平均分: --");
        }
    }

    /**
     * 添加成绩。
     */
    private void doAddGrade() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                    "请先选择一名学生。", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        GradeDialog dialog = new GradeDialog(parent);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                gradeService.addGrade(selected.getId(),
                        dialog.getCourseName(), dialog.getScore());
                loadGrades();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent,
                        "添加失败: " + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 修改成绩。
     */
    private void doEditGrade() {
        Student selected = getSelectedStudent();
        int row = table.getSelectedRow();
        if (selected == null || row < 0) return;

        GradeEntry existing = tableModel.getGradeAt(row);
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        GradeDialog dialog = new GradeDialog(parent,
                existing.getCourseName(), existing.getScore());
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                gradeService.updateGrade(selected.getId(),
                        existing.getCourseName(), dialog.getScore());
                loadGrades();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent,
                        "修改失败: " + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 删除成绩。
     */
    private void doDeleteGrade() {
        Student selected = getSelectedStudent();
        int row = table.getSelectedRow();
        if (selected == null || row < 0) return;

        GradeEntry grade = tableModel.getGradeAt(row);
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);

        int choice = JOptionPane.showConfirmDialog(parent,
                "确定要删除 " + selected.getName() + " 的 "
                        + grade.getCourseName() + " 成绩吗？",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                gradeService.deleteGrade(selected.getId(), grade.getCourseName());
                loadGrades();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent,
                        "删除失败: " + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 获取当前选中的学生。
     */
    private Student getSelectedStudent() {
        return (Student) studentCombo.getSelectedItem();
    }

    /**
     * 刷新学生下拉列表。
     */
    public void refreshStudentList() {
        Student current = getSelectedStudent();
        studentCombo.removeAllItems();
        for (Student s : studentService.getAllStudents()) {
            studentCombo.addItem(s);
        }
        // 尝试恢复之前的选择
        if (current != null) {
            for (int i = 0; i < studentCombo.getItemCount(); i++) {
                if (studentCombo.getItemAt(i).getId().equals(current.getId())) {
                    studentCombo.setSelectedIndex(i);
                    return;
                }
            }
        }
        // 否则加载第一个
        loadGrades();
    }
}
