package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.ReportData.ClassCourseAverageData;
import model.ReportData.StudentReportData;
import model.ReportData.StudentScoreRow;
import model.Student;

/**
 * 统计服务实现。
 */
public class StatisticsServiceImpl implements StatisticsService {
    private final StudentService studentService;
    private final GradeServiceImpl gradeService;

    public StatisticsServiceImpl(StudentService studentService,
                                  GradeService gradeService) {
        this.studentService = studentService;
        this.gradeService = (GradeServiceImpl) gradeService;
    }

    // ==================== 数据返回方法（供 GUI 调用） ====================

    @Override
    public StudentReportData getAllStudentsReportData() {
        List<Student> students = studentService.getAllStudents();
        List<StudentScoreRow> rows = new ArrayList<>();
        for (Student student : students) {
            double avg = gradeService.getAverage(student.getId());
            rows.add(new StudentScoreRow(student.getId(), student.getName(), avg));
        }
        return new StudentReportData(rows, rows.size());
    }

    @Override
    public ClassCourseAverageData getClassAverageForCourseData(String className, String courseName) {
        if (className == null || className.trim().isEmpty()
                || courseName == null || courseName.trim().isEmpty()) {
            return new ClassCourseAverageData(
                    className != null ? className : "",
                    courseName != null ? courseName : "",
                    0.0, 0, false);
        }

        String targetClass = className.trim();
        String targetCourse = courseName.trim();

        // 收集该班级的所有学生
        List<Student> classStudents = new ArrayList<>();
        for (Student student : studentService.getAllStudents()) {
            if (student.getClassName().equals(targetClass)) {
                classStudents.add(student);
            }
        }

        if (classStudents.isEmpty()) {
            return new ClassCourseAverageData(targetClass, targetCourse, 0.0, 0, false);
        }

        // 计算该班级该课程的平均分
        Map<String, Map<String, Double>> gradeMap = gradeService.getGradeMap();
        double totalScore = 0.0;
        int count = 0;

        for (Student student : classStudents) {
            Map<String, Double> studentGrades = gradeMap.get(student.getId());
            if (studentGrades != null) {
                Double score = studentGrades.get(targetCourse);
                if (score != null) {
                    totalScore += score;
                    count++;
                }
            }
        }

        if (count == 0) {
            // classStudents.size() > 0 表示班级有学生，但无人选修此课程
            return new ClassCourseAverageData(targetClass, targetCourse, 0.0,
                    classStudents.size(), false);
        }

        double avg = totalScore / count;
        return new ClassCourseAverageData(targetClass, targetCourse, avg, count, true);
    }

    // ==================== 控制台打印方法（委托给数据方法） ====================

    @Override
    public void printAllStudentsReport() {
        StudentReportData data = getAllStudentsReportData();

        if (data.isEmpty()) {
            System.out.println("暂无学生数据。");
            return;
        }

        System.out.println();
        System.out.println("==================== 全部学生成绩单 ====================");
        System.out.printf("%-10s %-10s %-10s%n", "学号", "姓名", "平均分");
        System.out.println("----------------------------------------------------");

        for (StudentScoreRow row : data.rows()) {
            System.out.printf("%-10s %-10s %10.2f%n",
                    row.studentId(), row.studentName(), row.averageScore());
        }
        System.out.println("====================================================");
        System.out.println("共 " + data.totalCount() + " 名学生");
    }

    @Override
    public void printClassAverageForCourse(String className, String courseName) {
        if (className == null || className.trim().isEmpty()) {
            System.out.println("错误: 班级名称不能为空");
            return;
        }
        if (courseName == null || courseName.trim().isEmpty()) {
            System.out.println("错误: 课程名称不能为空");
            return;
        }

        ClassCourseAverageData data = getClassAverageForCourseData(className, courseName);

        System.out.println();
        System.out.println("===== 班级课程统计 =====");
        System.out.println("班级: " + data.className());
        System.out.println("课程: " + data.courseName());

        if (!data.hasData()) {
            if (data.studentCount() > 0) {
                // 班级有学生但无人选修此课程
                System.out.println("该班级没有学生选修此课程。");
            } else {
                System.out.println("班级 " + data.className() + " 没有学生。");
            }
        } else {
            System.out.printf("平均分: %.2f (共 %d 名学生)%n", data.average(), data.studentCount());
        }
        System.out.println("========================");
    }
}
