package service;

import model.ReportData.StudentReportData;
import model.ReportData.ClassCourseAverageData;

/**
 * 统计服务接口。
 */
public interface StatisticsService {
    /**
     * 打印所有学生的成绩单（学号、姓名、平均分）。
     */
    void printAllStudentsReport();

    /**
     * 按班级统计某门课程的平均分。
     */
    void printClassAverageForCourse(String className, String courseName);

    /**
     * 获取全部学生成绩单数据（供 GUI 调用）。
     */
    StudentReportData getAllStudentsReportData();

    /**
     * 获取按班级统计的课程平均分数据（供 GUI 调用）。
     */
    ClassCourseAverageData getClassAverageForCourseData(String className, String courseName);
}
