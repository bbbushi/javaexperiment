package service;

import model.Student;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 学生管理服务接口。
 */
public interface StudentService {
    /**
     * 添加学生。学号已存在时抛出 IllegalArgumentException。
     */
    void addStudent(Student student) throws IllegalArgumentException;

    /**
     * 按学号删除学生。学生不存在时抛出 NoSuchElementException。
     */
    void deleteStudent(String id) throws NoSuchElementException;

    /**
     * 更新学生信息（姓名和班级）。学生不存在时抛出 NoSuchElementException。
     */
    void updateStudent(String id, String newName, String newClassName)
            throws NoSuchElementException;

    /**
     * 按学号精确查找。学生不存在时抛出 NoSuchElementException。
     */
    Student findById(String id) throws NoSuchElementException;

    /**
     * 按姓名模糊查找。返回匹配的学生列表，无匹配时返回空列表。
     */
    List<Student> findByName(String name);

    /**
     * 获取所有学生列表。
     */
    List<Student> getAllStudents();

    /**
     * 判断学号是否已存在。
     */
    boolean exists(String id);
}
