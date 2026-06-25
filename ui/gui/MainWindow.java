package ui.gui;

import service.DataPersistenceService;
import service.GradeService;
import service.StatisticsService;
import service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/**
 * GUI 主窗口。包含菜单栏、三个标签页面板和底部状态栏。
 */
public class MainWindow extends JFrame {
    private final StudentService studentService;
    private final GradeService gradeService;
    private final StatisticsService statisticsService;
    private final DataPersistenceService persistenceService;

    private JLabel statusLabel;
    private JTabbedPane tabbedPane;

    // 面板引用，用于数据刷新通知
    private StudentPanel studentPanel;
    private GradePanel gradePanel;
    private StatisticsPanel statisticsPanel;

    public MainWindow(StudentService studentService, GradeService gradeService,
                       StatisticsService statisticsService, DataPersistenceService persistenceService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
        this.statisticsService = statisticsService;
        this.persistenceService = persistenceService;

        initComponents();
        setTitle("学生成绩管理系统");
        setSize(1024, 768);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        // 窗口关闭时询问保存
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 菜单栏
        MainMenuBar menuBar = new MainMenuBar(this);
        setJMenuBar(menuBar);

        // 中央标签页
        tabbedPane = new JTabbedPane();

        studentPanel = new StudentPanel(studentService, gradeService);
        gradePanel = new GradePanel(studentService, gradeService);
        statisticsPanel = new StatisticsPanel(studentService, gradeService, statisticsService);

        tabbedPane.addTab("学生管理", studentPanel);
        tabbedPane.addTab("成绩管理", gradePanel);
        tabbedPane.addTab("统计报表", statisticsPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // 底部状态栏
        statusLabel = new JLabel("就绪");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        add(statusLabel, BorderLayout.SOUTH);

        updateStatusBar();
    }

    /**
     * 更新状态栏：显示学生数量。
     */
    public void updateStatusBar() {
        int count = studentService.getAllStudents().size();
        statusLabel.setText("学生数: " + count + " | 就绪");
    }

    /**
     * 加载数据（从菜单触发）。
     */
    public void loadData() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                persistenceService.loadData();
                return null;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    refreshAllPanels();
                    updateStatusBar();
                    JOptionPane.showMessageDialog(MainWindow.this,
                            "数据加载成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainWindow.this,
                            "加载数据失败: " + e.getCause().getMessage(),
                            "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /**
     * 保存数据（从菜单触发）。
     */
    public void saveData() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                persistenceService.saveData();
                return null;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    updateStatusBar();
                    JOptionPane.showMessageDialog(MainWindow.this,
                            "数据保存成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainWindow.this,
                            "保存数据失败: " + e.getCause().getMessage(),
                            "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /**
     * 刷新所有面板。
     */
    public void refreshAllPanels() {
        studentPanel.refresh();
        gradePanel.refreshStudentList();
        statisticsPanel.refresh();
    }

    /**
     * 退出确认对话框。
     */
    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "是否保存数据后退出？\n（选择【否】将丢弃未保存的更改）",
                "退出确认",
                JOptionPane.YES_NO_CANCEL_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                persistenceService.saveData();
            } catch (IOException e) {
                int retry = JOptionPane.showConfirmDialog(this,
                        "保存失败: " + e.getMessage() + "\n仍然退出？",
                        "保存错误",
                        JOptionPane.YES_NO_OPTION);
                if (retry != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            dispose();
        } else if (choice == JOptionPane.NO_OPTION) {
            dispose();
        }
        // CANCEL 或关闭对话框：不做任何操作
    }
}
