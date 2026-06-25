package service;

import model.GradeEntry;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 成绩管理服务接口。
 */
public interface GradeService {
    /**
     * 为某学生录入一门课程成绩。
     * 学生不存在时抛出 NoSuchElementException，
     * 该课程已有成绩时抛出 IllegalArgumentException。
     */
    void addGrade(String studentId, String courseName, double score)
            throws NoSuchElementException, IllegalArgumentException;

    /**
     * 修改某学生某课程的成绩。
     * 学生或课程记录不存在时抛出 NoSuchElementException。
     */
    void updateGrade(String studentId, String courseName, double newScore)
            throws NoSuchElementException;

    /**
     * 删除某学生某课程的成绩记录。
     * 学生或课程记录不存在时抛出 NoSuchElementException。
     */
    void deleteGrade(String studentId, String courseName)
            throws NoSuchElementException;

    /**
     * 查看某学生的所有课程成绩。
     * 学生不存在时抛出 NoSuchElementException。
     */
    List<GradeEntry> getGrades(String studentId) throws NoSuchElementException;

    /**
     * 获取某学生的平均分。
     * 学生不存在时抛出 NoSuchElementException，无成绩时返回 0.0。
     */
    double getAverage(String studentId) throws NoSuchElementException;

    /**
     * 删除某学生的所有成绩记录（用于删除学生时的级联操作）。
     */
    void deleteAllGradesForStudent(String studentId);
}
