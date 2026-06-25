package ui.gui.tablemodel;

import model.Student;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生表格模型。列：学号 | 姓名 | 班级。
 */
public class StudentTableModel extends AbstractTableModel {
    private final String[] columnNames = {"学号", "姓名", "班级"};
    private List<Student> students = new ArrayList<>();

    /**
     * 从服务层重新加载全部学生数据。
     */
    public void refresh(List<Student> allStudents) {
        this.students = new ArrayList<>(allStudents);
        fireTableDataChanged();
    }

    /**
     * 用过滤后的列表更新显示（不改变服务层数据）。
     */
    public void setStudents(List<Student> filtered) {
        this.students = new ArrayList<>(filtered);
        fireTableDataChanged();
    }

    public Student getStudentAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < students.size()) {
            return students.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return students.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Student s = students.get(rowIndex);
        switch (columnIndex) {
            case 0: return s.getId();
            case 1: return s.getName();
            case 2: return s.getClassName();
            default: return null;
        }
    }
}
