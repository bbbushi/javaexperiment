package service;

import model.Student;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

/**
 * 数据持久化服务实现。使用文本文件存储学生和成绩数据。
 */
public class DataPersistenceServiceImpl implements DataPersistenceService {
    private static final String STUDENTS_FILE = "students.txt";
    private static final String GRADES_FILE = "grades.txt";

    private final StudentServiceImpl studentService;
    private final GradeServiceImpl gradeService;

    public DataPersistenceServiceImpl(StudentService studentService,
                                       GradeService gradeService) {
        // 需要实现类提供的包级别访问方法，所以用具体类型
        this.studentService = (StudentServiceImpl) studentService;
        this.gradeService = (GradeServiceImpl) gradeService;
    }

    @Override
    public void loadData() throws IOException {
        loadStudents();
        loadGrades();
    }

    private void loadStudents() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                // 跳过空行和注释行
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    String[] parts = line.split(",", 3);
                    if (parts.length < 3) {
                        System.out.println("警告: students.txt 第 " + lineNum
                                + " 行格式不正确，已跳过: " + line);
                        continue;
                    }
                    Student student = new Student(parts[0].trim(),
                            parts[1].trim(), parts[2].trim());
                    studentService.addStudent(student);
                } catch (IllegalArgumentException e) {
                    System.out.println("警告: students.txt 第 " + lineNum
                            + " 行数据无效 (" + e.getMessage() + ")，已跳过: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("未找到 " + STUDENTS_FILE + "，从空数据开始。");
        }
    }

    private void loadGrades() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(GRADES_FILE))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    String[] parts = line.split(",", 3);
                    if (parts.length < 3) {
                        System.out.println("警告: grades.txt 第 " + lineNum
                                + " 行格式不正确，已跳过: " + line);
                        continue;
                    }
                    String studentId = parts[0].trim();
                    String courseName = parts[1].trim();
                    double score = Double.parseDouble(parts[2].trim());

                    if (!studentService.exists(studentId)) {
                        System.out.println("警告: grades.txt 第 " + lineNum
                                + " 行的学号 " + studentId + " 不存在，已跳过");
                        continue;
                    }
                    gradeService.addGrade(studentId, courseName, score);
                } catch (IllegalArgumentException e) {
                    System.out.println("警告: grades.txt 第 " + lineNum
                            + " 行数据无效 (" + e.getMessage() + ")，已跳过: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("未找到 " + GRADES_FILE + "，从空数据开始。");
        }
    }

    @Override
    public void saveData() throws IOException {
        saveStudents();
        saveGrades();
    }

    private void saveStudents() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STUDENTS_FILE))) {
            writer.write("# 学生数据文件 - 请勿手动编辑");
            writer.newLine();
            writer.write("# 格式: 学号,姓名,班级");
            writer.newLine();
            for (Student student : studentService.getAllStudents()) {
                writer.write(student.toFileString());
                writer.newLine();
            }
        }
    }

    private void saveGrades() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(GRADES_FILE))) {
            writer.write("# 成绩数据文件 - 请勿手动编辑");
            writer.newLine();
            writer.write("# 格式: 学号,课程名,分数");
            writer.newLine();
            Map<String, Map<String, Double>> gradeMap = gradeService.getGradeMap();
            for (Map.Entry<String, Map<String, Double>> studentEntry : gradeMap.entrySet()) {
                String studentId = studentEntry.getKey();
                for (Map.Entry<String, Double> gradeEntry : studentEntry.getValue().entrySet()) {
                    writer.write(studentId + "," + gradeEntry.getKey() + ","
                            + gradeEntry.getValue());
                    writer.newLine();
                }
            }
        }
    }
}
