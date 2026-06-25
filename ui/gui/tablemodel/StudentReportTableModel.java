package ui.gui.tablemodel;

import model.ReportData.StudentScoreRow;
import model.ReportData.StudentReportData;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生成绩报表表格模型。列：学号 | 姓名 | 平均分。
 */
public class StudentReportTableModel extends AbstractTableModel {
    private final String[] columnNames = {"学号", "姓名", "平均分"};
    private List<StudentScoreRow> rows = new ArrayList<>();

    /**
     * 从统计数据更新模型。
     */
    public void setReportData(StudentReportData data) {
        this.rows = data != null ? new ArrayList<>(data.rows()) : new ArrayList<>();
        fireTableDataChanged();
    }

    /**
     * 清空数据。
     */
    public void clear() {
        this.rows.clear();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return rows.size();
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
        StudentScoreRow row = rows.get(rowIndex);
        switch (columnIndex) {
            case 0: return row.studentId();
            case 1: return row.studentName();
            case 2: return String.format("%.2f", row.averageScore());
            default: return null;
        }
    }
}
