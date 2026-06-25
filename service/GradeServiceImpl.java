package service;

import model.GradeEntry;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * 成绩管理服务实现。
 * 数据结构: Map<学号, Map<课程名, 分数>>
 */
public class GradeServiceImpl implements GradeService {
    private final Map<String, Map<String, Double>> gradeMap;
    private final StudentService studentService;

    public GradeServiceImpl(StudentService studentService) {
        this.gradeMap = new LinkedHashMap<>();
        this.studentService = studentService;
    }

    @Override
    public void addGrade(String studentId, String courseName, double score)
            throws NoSuchElementException, IllegalArgumentException {
        if (!studentService.exists(studentId)) {
            throw new NoSuchElementException("学号 " + studentId + " 的学生不存在");
        }
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("分数必须在 0-100 之间");
        }

        gradeMap.putIfAbsent(studentId, new LinkedHashMap<>());
        Map<String, Double> studentGrades = gradeMap.get(studentId);
        String trimmedCourse = courseName.trim();
        if (studentGrades.containsKey(trimmedCourse)) {
            throw new IllegalArgumentException(
                    "学生 " + studentId + " 的课程 " + trimmedCourse + " 已有成绩记录");
        }
        studentGrades.put(trimmedCourse, score);
    }

    @Override
    public void updateGrade(String studentId, String courseName, double newScore)
            throws NoSuchElementException {
        if (!studentService.exists(studentId)) {
            throw new NoSuchElementException("学号 " + studentId + " 的学生不存在");
        }
        Map<String, Double> studentGrades = gradeMap.get(studentId);
        if (studentGrades == null) {
            throw new NoSuchElementException("学生 " + studentId + " 没有任何成绩记录");
        }
        String trimmedCourse = courseName.trim();
        if (!studentGrades.containsKey(trimmedCourse)) {
            throw new NoSuchElementException(
                    "学生 " + studentId + " 的课程 " + trimmedCourse + " 成绩记录不存在");
        }
        if (newScore < 0 || newScore > 100) {
            throw new IllegalArgumentException("分数必须在 0-100 之间");
        }
        studentGrades.put(trimmedCourse, newScore);
    }

    @Override
    public void deleteGrade(String studentId, String courseName)
            throws NoSuchElementException {
        if (!studentService.exists(studentId)) {
            throw new NoSuchElementException("学号 " + studentId + " 的学生不存在");
        }
        Map<String, Double> studentGrades = gradeMap.get(studentId);
        if (studentGrades == null) {
            throw new NoSuchElementException("学生 " + studentId + " 没有任何成绩记录");
        }
        String trimmedCourse = courseName.trim();
        if (!studentGrades.containsKey(trimmedCourse)) {
            throw new NoSuchElementException(
                    "学生 " + studentId + " 的课程 " + trimmedCourse + " 成绩记录不存在");
        }
        studentGrades.remove(trimmedCourse);
        // 如果该学生没有成绩了，清理外层 Map
        if (studentGrades.isEmpty()) {
            gradeMap.remove(studentId);
        }
    }

    @Override
    public List<GradeEntry> getGrades(String studentId) throws NoSuchElementException {
        if (!studentService.exists(studentId)) {
            throw new NoSuchElementException("学号 " + studentId + " 的学生不存在");
        }
        List<GradeEntry> result = new ArrayList<>();
        Map<String, Double> studentGrades = gradeMap.get(studentId);
        if (studentGrades != null) {
            for (Map.Entry<String, Double> entry : studentGrades.entrySet()) {
                result.add(new GradeEntry(entry.getKey(), entry.getValue()));
            }
        }
        return result;
    }

    @Override
    public double getAverage(String studentId) throws NoSuchElementException {
        List<GradeEntry> grades = getGrades(studentId);
        if (grades.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (GradeEntry g : grades) {
            sum += g.getScore();
        }
        return sum / grades.size();
    }

    @Override
    public void deleteAllGradesForStudent(String studentId) {
        gradeMap.remove(studentId);
    }

    /**
     * 供持久化服务和统计服务使用的包级别访问方法。
     */
    Map<String, Map<String, Double>> getGradeMap() {
        return gradeMap;
    }
}
