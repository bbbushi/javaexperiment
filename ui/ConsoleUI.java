package ui;

import model.GradeEntry;
import model.Student;
import service.DataPersistenceService;
import service.DataPersistenceServiceImpl;
import service.GradeService;
import service.GradeServiceImpl;
import service.StatisticsService;
import service.StatisticsServiceImpl;
import service.StudentService;
import service.StudentServiceImpl;
import util.InputValidator;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 控制台用户界面。主入口，包含菜单循环和用户交互逻辑。
 *
 * 编译运行：
 *   cd javaexperiment
 *   javac model/*.java service/*.java util/*.java ui/*.java
 *   java ui.ConsoleUI
 */
public class ConsoleUI {
    private final StudentService studentService;
    private final GradeService gradeService;
    private final StatisticsService statisticsService;
    private final DataPersistenceService persistenceService;
    private final Scanner scanner;

    public ConsoleUI() {
        this.studentService = new StudentServiceImpl();
        this.gradeService = new GradeServiceImpl(studentService);
        this.statisticsService = new StatisticsServiceImpl(studentService, gradeService);
        this.persistenceService = new DataPersistenceServiceImpl(studentService, gradeService);
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        // 启动时加载数据
        try {
            persistenceService.loadData();
        } catch (IOException e) {
            System.out.println("加载数据失败: " + e.getMessage());
        }

        System.out.println();
        System.out.println("========================================");
        System.out.println("    欢迎使用学生成绩管理系统");
        System.out.println("========================================");

        // 主菜单循环
        boolean running = true;
        while (running) {
            showMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleStudentManagement();
                    break;
                case "2":
                    handleGradeManagement();
                    break;
                case "3":
                    handleStatistics();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("无效选项，请输入 0-3。");
            }
        }

        // 退出时保存数据
        try {
            persistenceService.saveData();
            System.out.println("数据已保存。");
        } catch (IOException e) {
            System.out.println("保存数据失败: " + e.getMessage());
        }
        System.out.println("再见！");
    }

    // ==================== 主菜单 ====================

    private void showMainMenu() {
        System.out.println();
        System.out.println("===== 主菜单 =====");
        System.out.println("1. 学生管理");
        System.out.println("2. 成绩管理");
        System.out.println("3. 统计报表");
        System.out.println("0. 退出");
        System.out.print("请选择 > ");
    }

    // ==================== 学生管理子菜单 ====================

    private void handleStudentManagement() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("===== 学生管理 =====");
            System.out.println("1. 添加学生");
            System.out.println("2. 删除学生");
            System.out.println("3. 修改学生信息");
            System.out.println("4. 按学号查询");
            System.out.println("5. 按姓名查询");
            System.out.println("6. 列出全部学生");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择 > ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": doAddStudent(); break;
                    case "2": doDeleteStudent(); break;
                    case "3": doUpdateStudent(); break;
                    case "4": doFindById(); break;
                    case "5": doFindByName(); break;
                    case "6": doListAllStudents(); break;
                    case "0": back = true; break;
                    default: System.out.println("无效选项，请输入 0-6。");
                }
            } catch (Exception e) {
                System.out.println("错误: " + e.getMessage());
            }
        }
    }

    private void doAddStudent() {
        System.out.print("请输入学号: ");
        String id = scanner.nextLine().trim();
        if (!InputValidator.isValidId(id)) {
            System.out.println("错误: 学号不能为空且只能包含字母、数字和连字符。");
            return;
        }
        System.out.print("请输入姓名: ");
        String name = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(name)) {
            System.out.println("错误: 姓名不能为空。");
            return;
        }
        System.out.print("请输入班级: ");
        String className = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(className)) {
            System.out.println("错误: 班级不能为空。");
            return;
        }

        Student student = new Student(id, name, className);
        studentService.addStudent(student);
        System.out.println("学生 " + id + " " + name + " 添加成功！");
    }

    private void doDeleteStudent() {
        System.out.print("请输入要删除的学号: ");
        String id = scanner.nextLine().trim();
        if (!InputValidator.isValidId(id)) {
            System.out.println("错误: 学号格式不正确。");
            return;
        }
        // 级联删除成绩
        ((GradeServiceImpl) gradeService).deleteAllGradesForStudent(id);
        studentService.deleteStudent(id);
        System.out.println("学生 " + id + " 及其成绩已删除。");
    }

    private void doUpdateStudent() {
        System.out.print("请输入要修改的学号: ");
        String id = scanner.nextLine().trim();
        if (!InputValidator.isValidId(id)) {
            System.out.println("错误: 学号格式不正确。");
            return;
        }
        // 确认学生存在
        Student old = studentService.findById(id);
        System.out.println("当前信息: " + old);

        System.out.print("请输入新姓名（留空表示不修改）: ");
        String newName = scanner.nextLine().trim();
        System.out.print("请输入新班级（留空表示不修改）: ");
        String newClassName = scanner.nextLine().trim();

        studentService.updateStudent(id,
                newName.isEmpty() ? null : newName,
                newClassName.isEmpty() ? null : newClassName);
        System.out.println("学生信息已更新。");
    }

    private void doFindById() {
        System.out.print("请输入学号: ");
        String id = scanner.nextLine().trim();
        if (!InputValidator.isValidId(id)) {
            System.out.println("错误: 学号格式不正确。");
            return;
        }
        Student student = studentService.findById(id);
        System.out.println("查询结果:");
        System.out.printf("%-10s %-10s %-20s%n", "学号", "姓名", "班级");
        System.out.println(student);
    }

    private void doFindByName() {
        System.out.print("请输入姓名（支持模糊查询）: ");
        String name = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(name)) {
            System.out.println("错误: 姓名不能为空。");
            return;
        }
        List<Student> results = studentService.findByName(name);
        if (results.isEmpty()) {
            System.out.println("未找到姓名包含 \"" + name + "\" 的学生。");
        } else {
            System.out.println("查询结果（共 " + results.size() + " 人）:");
            System.out.printf("%-10s %-10s %-20s%n", "学号", "姓名", "班级");
            System.out.println("---------------------------------------------");
            for (Student s : results) {
                System.out.println(s);
            }
        }
    }

    private void doListAllStudents() {
        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("暂无学生数据。");
        } else {
            System.out.println("全部学生（共 " + students.size() + " 人）:");
            System.out.printf("%-10s %-10s %-20s%n", "学号", "姓名", "班级");
            System.out.println("---------------------------------------------");
            for (Student s : students) {
                System.out.println(s);
            }
        }
    }

    // ==================== 成绩管理子菜单 ====================

    private void handleGradeManagement() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("===== 成绩管理 =====");
            System.out.println("1. 录入成绩");
            System.out.println("2. 修改成绩");
            System.out.println("3. 删除成绩");
            System.out.println("4. 查看学生成绩");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择 > ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": doAddGrade(); break;
                    case "2": doUpdateGrade(); break;
                    case "3": doDeleteGrade(); break;
                    case "4": doViewGrades(); break;
                    case "0": back = true; break;
                    default: System.out.println("无效选项，请输入 0-4。");
                }
            } catch (Exception e) {
                System.out.println("错误: " + e.getMessage());
            }
        }
    }

    private void doAddGrade() {
        String studentId = promptStudentId();
        if (studentId == null) return;

        System.out.print("请输入课程名称: ");
        String courseName = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(courseName)) {
            System.out.println("错误: 课程名称不能为空。");
            return;
        }

        System.out.print("请输入分数 (0-100): ");
        String scoreStr = scanner.nextLine().trim();
        if (!InputValidator.isValidScore(scoreStr)) {
            System.out.println("错误: 分数必须为 0-100 之间的数字。");
            return;
        }

        double score = Double.parseDouble(scoreStr);
        gradeService.addGrade(studentId, courseName, score);
        System.out.println("成绩录入成功: " + studentId + " " + courseName + " = " + score);
    }

    private void doUpdateGrade() {
        String studentId = promptStudentId();
        if (studentId == null) return;

        System.out.print("请输入课程名称: ");
        String courseName = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(courseName)) {
            System.out.println("错误: 课程名称不能为空。");
            return;
        }

        System.out.print("请输入新分数 (0-100): ");
        String scoreStr = scanner.nextLine().trim();
        if (!InputValidator.isValidScore(scoreStr)) {
            System.out.println("错误: 分数必须为 0-100 之间的数字。");
            return;
        }

        double score = Double.parseDouble(scoreStr);
        gradeService.updateGrade(studentId, courseName, score);
        System.out.println("成绩修改成功: " + studentId + " " + courseName + " = " + score);
    }

    private void doDeleteGrade() {
        String studentId = promptStudentId();
        if (studentId == null) return;

        System.out.print("请输入课程名称: ");
        String courseName = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(courseName)) {
            System.out.println("错误: 课程名称不能为空。");
            return;
        }

        gradeService.deleteGrade(studentId, courseName);
        System.out.println("成绩删除成功。");
    }

    private void doViewGrades() {
        String studentId = promptStudentId();
        if (studentId == null) return;

        // 显示学生基本信息
        try {
            Student student = studentService.findById(studentId);
            System.out.println("学生: " + student.getId() + " " + student.getName()
                    + " (" + student.getClassName() + ")");
        } catch (NoSuchElementException e) {
            System.out.println("错误: " + e.getMessage());
            return;
        }

        List<GradeEntry> grades = gradeService.getGrades(studentId);
        if (grades.isEmpty()) {
            System.out.println("该学生暂无成绩记录。");
        } else {
            System.out.println("课程成绩:");
            System.out.println("----------------------------");
            for (GradeEntry g : grades) {
                System.out.println(g);
            }
            System.out.println("----------------------------");
            double avg = gradeService.getAverage(studentId);
            System.out.printf("平均分: %.2f (共 %d 门课程)%n", avg, grades.size());
        }
    }

    /**
     * 提示输入学号并校验是否存在。返回学号，校验失败返回 null。
     */
    private String promptStudentId() {
        System.out.print("请输入学号: ");
        String studentId = scanner.nextLine().trim();
        if (!InputValidator.isValidId(studentId)) {
            System.out.println("错误: 学号格式不正确。");
            return null;
        }
        if (!studentService.exists(studentId)) {
            System.out.println("错误: 学号 " + studentId + " 的学生不存在，请先添加学生。");
            return null;
        }
        return studentId;
    }

    // ==================== 统计报表子菜单 ====================

    private void handleStatistics() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("===== 统计报表 =====");
            System.out.println("1. 全部学生成绩单");
            System.out.println("2. 按班级统计课程平均分");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择 > ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        statisticsService.printAllStudentsReport();
                        break;
                    case "2":
                        doClassAverage();
                        break;
                    case "0":
                        back = true;
                        break;
                    default:
                        System.out.println("无效选项，请输入 0-2。");
                }
            } catch (Exception e) {
                System.out.println("错误: " + e.getMessage());
            }
        }
    }

    private void doClassAverage() {
        System.out.print("请输入班级名称: ");
        String className = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(className)) {
            System.out.println("错误: 班级名称不能为空。");
            return;
        }
        System.out.print("请输入课程名称: ");
        String courseName = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(courseName)) {
            System.out.println("错误: 课程名称不能为空。");
            return;
        }
        statisticsService.printClassAverageForCourse(className, courseName);
    }

    // ==================== 入口 ====================

    public static void main(String[] args) {
        ConsoleUI app = new ConsoleUI();
        app.start();
    }
}
