package service;

import model.Student;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * 学生管理服务实现。使用 LinkedHashMap 按插入顺序存储学生。
 */
public class StudentServiceImpl implements StudentService {
    private final Map<String, Student> studentMap;

    public StudentServiceImpl() {
        this.studentMap = new LinkedHashMap<>();
    }

    @Override
    public void addStudent(Student student) throws IllegalArgumentException {
        if (student == null) {
            throw new IllegalArgumentException("学生对象不能为空");
        }
        if (studentMap.containsKey(student.getId())) {
            throw new IllegalArgumentException("学号 " + student.getId() + " 已存在");
        }
        studentMap.put(student.getId(), student);
    }

    @Override
    public void deleteStudent(String id) throws NoSuchElementException {
        if (!studentMap.containsKey(id)) {
            throw new NoSuchElementException("学号 " + id + " 的学生不存在");
        }
        studentMap.remove(id);
    }

    @Override
    public void updateStudent(String id, String newName, String newClassName)
            throws NoSuchElementException {
        Student student = studentMap.get(id);
        if (student == null) {
            throw new NoSuchElementException("学号 " + id + " 的学生不存在");
        }
        if (newName != null && !newName.trim().isEmpty()) {
            student.setName(newName.trim());
        }
        if (newClassName != null && !newClassName.trim().isEmpty()) {
            student.setClassName(newClassName.trim());
        }
    }

    @Override
    public Student findById(String id) throws NoSuchElementException {
        Student student = studentMap.get(id);
        if (student == null) {
            throw new NoSuchElementException("学号 " + id + " 的学生不存在");
        }
        return student;
    }

    @Override
    public List<Student> findByName(String name) {
        List<Student> result = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            return result;
        }
        String keyword = name.trim().toLowerCase();
        for (Student student : studentMap.values()) {
            if (student.getName().toLowerCase().contains(keyword)) {
                result.add(student);
            }
        }
        return result;
    }

    @Override
    public List<Student> getAllStudents() {
        return new ArrayList<>(studentMap.values());
    }

    @Override
    public boolean exists(String id) {
        return id != null && studentMap.containsKey(id);
    }

    /**
     * 供持久化服务使用的包级别访问方法。
     */
    Map<String, Student> getStudentMap() {
        return studentMap;
    }
}
