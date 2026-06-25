package ui.gui;

import model.ReportData.ClassCourseAverageData;
import model.ReportData.StudentReportData;
import model.Student;
import service.GradeService;
import service.StatisticsService;
import service.StudentService;
import ui.gui.tablemodel.StudentReportTableModel;

import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.Set;

/**
 * 统计报表面板。全部学生成绩单 + 按班级/课程的筛选统计。
 */
public class StatisticsPanel extends JPanel {
    private final StudentService studentService;
    private final GradeService gradeService;
    private final StatisticsService statisticsService;

    private JTable reportTable;
    private StudentReportTableModel reportModel;

    private JComboBox<String> classCombo;
    private JTextField courseField;
    private JButton queryBtn;
    private JLabel resultLabel;

    public StatisticsPanel(StudentService studentService, GradeService gradeService,
                            StatisticsService statisticsService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
        this.statisticsService = statisticsService;
        setLayout(new BorderLayout());
        initSplitPane();

        // 底部刷新按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("刷新报表");
        refreshBtn.addActionListener(e -> refresh());
        bottomPanel.add(refreshBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void initSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.6);
        splitPane.setDividerLocation(350);

        // 上部分：全部学生成绩单
        JPanel upperPanel = new JPanel(new BorderLayout());
        upperPanel.setBorder(BorderFactory.createTitledBorder("全部学生成绩单"));

        reportModel = new StudentReportTableModel();
        reportTable = new JTable(reportModel);
        reportTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        reportTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(100);

        upperPanel.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        splitPane.setTopComponent(upperPanel);

        // 下部分：按班级统计课程平均分
        JPanel lowerPanel = new JPanel(new BorderLayout());
        lowerPanel.setBorder(BorderFactory.createTitledBorder("按班级统计课程平均分"));

        JPanel queryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        queryPanel.add(new JLabel("班级："));
        classCombo = new JComboBox<>();
        queryPanel.add(classCombo);

        queryPanel.add(new JLabel("课程："));
        courseField = new JTextField(12);
        queryPanel.add(courseField);

        queryBtn = new JButton("查询");
        queryBtn.addActionListener(e -> doQuery());
        queryPanel.add(queryBtn);

        lowerPanel.add(queryPanel, BorderLayout.NORTH);

        resultLabel = new JLabel("请选择班级并输入课程名称后点击查询");
        resultLabel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 10));
        lowerPanel.add(resultLabel, BorderLayout.CENTER);

        splitPane.setBottomComponent(lowerPanel);
        add(splitPane, BorderLayout.CENTER);
    }

    /**
     * 查询班级课程平均分。
     */
    private void doQuery() {
        String className = (String) classCombo.getSelectedItem();
        String courseName = courseField.getText().trim();

        if (className == null || className.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "请先添加学生，确保有可选班级。",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (courseName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "请输入课程名称。",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            courseField.requestFocusInWindow();
            return;
        }

        ClassCourseAverageData data = statisticsService.getClassAverageForCourseData(
                className, courseName);

        if (!data.hasData()) {
            if (data.studentCount() > 0) {
                resultLabel.setText(className + " 班没有学生选修" + courseName + "课程。");
            } else {
                resultLabel.setText("班级 " + className + " 没有学生。");
            }
        } else {
            resultLabel.setText(String.format("%s 班 %s 课程 — 平均分: %.2f（共 %d 名学生）",
                    data.className(), data.courseName(),
                    data.average(), data.studentCount()));
        }
    }

    /**
     * 刷新全部内容：报表 + 班级列表。
     */
    public void refresh() {
        // 刷新报表
        StudentReportData reportData = statisticsService.getAllStudentsReportData();
        reportModel.setReportData(reportData);

        // 刷新班级下拉框
        String previousClass = (String) classCombo.getSelectedItem();
        Set<String> classSet = new HashSet<>();
        for (Student s : studentService.getAllStudents()) {
            classSet.add(s.getClassName());
        }
        classCombo.removeAllItems();
        for (String cn : classSet) {
            classCombo.addItem(cn);
        }
        if (previousClass != null) {
            classCombo.setSelectedItem(previousClass);
        }

        // 清空上次查询结果
        resultLabel.setText("请选择班级并输入课程名称后点击查询");
    }
}
