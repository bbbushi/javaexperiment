package ui.gui;

import model.Student;
import service.GradeService;
import service.GradeServiceImpl;
import service.StudentService;
import ui.gui.dialog.StudentDialog;
import ui.gui.tablemodel.StudentTableModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 学生管理面板。包含搜索工具栏、学生表格和增删改查操作。
 */
public class StudentPanel extends JPanel {
    private final StudentService studentService;
    private final GradeService gradeService;

    private JTable table;
    private StudentTableModel tableModel;
    private JTextField searchField;
    private JButton editBtn;
    private JButton deleteBtn;

    public StudentPanel(StudentService studentService, GradeService gradeService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
        setLayout(new BorderLayout());
        initToolbar();
        initTable();
        refresh();
    }

    private void initToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));

        toolbar.add(new JLabel("搜索："));
        searchField = new JTextField(15);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        toolbar.add(searchField);

        JButton addBtn = new JButton("添加");
        addBtn.addActionListener(e -> doAdd());
        toolbar.add(addBtn);

        editBtn = new JButton("编辑");
        editBtn.setEnabled(false);
        editBtn.addActionListener(e -> doEdit());
        toolbar.add(editBtn);

        deleteBtn = new JButton("删除");
        deleteBtn.setEnabled(false);
        deleteBtn.addActionListener(e -> doDelete());
        toolbar.add(deleteBtn);

        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());
        toolbar.add(refreshBtn);

        add(toolbar, BorderLayout.NORTH);
    }

    private void initTable() {
        tableModel = new StudentTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // 列宽初始值
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);

        // 双击打开编辑
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    doEdit();
                }
            }
        });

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
     * 添加学生。
     */
    private void doAdd() {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        StudentDialog dialog = new StudentDialog(parent);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                studentService.addStudent(dialog.getResult());
                refresh();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(parent,
                        "添加失败: " + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 编辑选中的学生。
     */
    private void doEdit() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        Student existing = tableModel.getStudentAt(row);
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        StudentDialog dialog = new StudentDialog(parent, existing);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                Student updated = dialog.getResult();
                // 学号不变，更新姓名和班级
                studentService.updateStudent(existing.getId(),
                        updated.getName(), updated.getClassName());
                refresh();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent,
                        "修改失败: " + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 删除选中的学生（级联删除成绩）。
     */
    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        Student student = tableModel.getStudentAt(row);
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);

        int choice = JOptionPane.showConfirmDialog(parent,
                "确定要删除学生 " + student.getId() + " " + student.getName()
                        + " 吗？\n（该学生的所有成绩也将被删除）",
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                // 级联删除成绩
                ((GradeServiceImpl) gradeService).deleteAllGradesForStudent(student.getId());
                studentService.deleteStudent(student.getId());
                refresh();
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (parentFrame instanceof MainWindow) {
                    ((MainWindow) parentFrame).updateStatusBar();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent,
                        "删除失败: " + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 根据搜索文本过滤表格。
     */
    private void filterTable() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            tableModel.setStudents(studentService.getAllStudents());
        } else {
            java.util.List<Student> filtered = new java.util.ArrayList<>();
            for (Student s : studentService.getAllStudents()) {
                if (s.getId().toLowerCase().contains(keyword)
                        || s.getName().toLowerCase().contains(keyword)
                        || s.getClassName().toLowerCase().contains(keyword)) {
                    filtered.add(s);
                }
            }
            tableModel.setStudents(filtered);
        }
    }

    /**
     * 刷新表格数据（从服务层重新加载）。
     */
    public void refresh() {
        tableModel.refresh(studentService.getAllStudents());
        searchField.setText("");
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (parent instanceof MainWindow) {
            ((MainWindow) parent).updateStatusBar();
        }
    }
}
