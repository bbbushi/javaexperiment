package model;

/**
 * 成绩条目：一门课程的成绩。不可变对象。
 */
public class GradeEntry {
    private final String courseName;
    private final double score;

    public GradeEntry(String courseName, double score) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("分数必须在 0-100 之间");
        }
        this.courseName = courseName.trim();
        this.score = score;
    }

    public String getCourseName() {
        return courseName;
    }

    public double getScore() {
        return score;
    }

    @Override
    public String toString() {
        return courseName + ": " + String.format("%.2f", score);
    }
}
