package ui.gui.tablemodel;

import model.GradeEntry;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩表格模型。列：课程名称 | 分数。
 */
public class GradeTableModel extends AbstractTableModel {
    private final String[] columnNames = {"课程名称", "分数"};
    private List<GradeEntry> grades = new ArrayList<>();

    /**
     * 设置当前学生的成绩列表。
     */
    public void setGrades(List<GradeEntry> gradeEntries) {
        this.grades = new ArrayList<>(gradeEntries);
        fireTableDataChanged();
    }

    /**
     * 清空成绩列表。
     */
    public void clear() {
        this.grades.clear();
        fireTableDataChanged();
    }

    public GradeEntry getGradeAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < grades.size()) {
            return grades.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return grades.size();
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
        GradeEntry g = grades.get(rowIndex);
        switch (columnIndex) {
            case 0: return g.getCourseName();
            case 1: return String.format("%.2f", g.getScore());
            default: return null;
        }
    }
}
