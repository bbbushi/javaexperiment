package model;

/**
 * 学生类，继承自 Person，增加班级信息。
 */
public class Student extends Person {
    private String className;

    public Student(String id, String name, String className) {
        super(id, name);
        if (className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("班级不能为空");
        }
        this.className = className.trim();
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        if (className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("班级不能为空");
        }
        this.className = className.trim();
    }

    @Override
    public String toString() {
        return String.format("%-10s %-10s %-20s", id, name, className);
    }

    @Override
    public String toFileString() {
        return id + "," + name + "," + className;
    }
}
