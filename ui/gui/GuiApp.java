package ui.gui;

import service.DataPersistenceService;
import service.DataPersistenceServiceImpl;
import service.GradeService;
import service.GradeServiceImpl;
import service.StatisticsService;
import service.StatisticsServiceImpl;
import service.StudentService;
import service.StudentServiceImpl;

import java.io.IOException;

/**
 * GUI 应用程序入口。负责服务实例化、装配和生命周期管理。
 * 参照 ConsoleUI 构造函数中的依赖注入模式。
 */
public class GuiApp {
    private final StudentService studentService;
    private final GradeService gradeService;
    private final StatisticsService statisticsService;
    private final DataPersistenceService persistenceService;

    public GuiApp() {
        this.studentService = new StudentServiceImpl();
        this.gradeService = new GradeServiceImpl(studentService);
        this.statisticsService = new StatisticsServiceImpl(studentService, gradeService);
        this.persistenceService = new DataPersistenceServiceImpl(studentService, gradeService);
    }

    public void start() {
        // 启动时加载数据
        try {
            persistenceService.loadData();
        } catch (IOException e) {
            // 首次运行可能无数据文件，静默处理
        }

        // 创建并显示主窗口
        MainWindow window = new MainWindow(
                studentService, gradeService, statisticsService, persistenceService);
        window.setVisible(true);
    }
}
