package model;

import java.util.List;

/**
 * 统计数据 DTO（数据传输对象）。使用 JDK 17+ Record 实现不可变数据容器。
 */
public class ReportData {

    /**
     * 单行学生成绩报表数据。
     */
    public record StudentScoreRow(String studentId, String studentName, double averageScore) {}

    /**
     * 全部学生成绩单。
     */
    public record StudentReportData(List<StudentScoreRow> rows, int totalCount) {
        public boolean isEmpty() {
            return rows.isEmpty();
        }
    }

    /**
     * 班级课程平均分统计结果。
     */
    public record ClassCourseAverageData(
            String className,
            String courseName,
            double average,
            int studentCount,
            boolean hasData) {}
}
