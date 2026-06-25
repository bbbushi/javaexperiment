package model;

/**
 * 抽象基类，表示人员信息，演示继承。
 */
public abstract class Person {
    protected String id;
    protected String name;

    public Person(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID 不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        this.id = id.trim();
        this.name = name.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        this.name = name.trim();
    }

    @Override
    public String toString() {
        return id + "," + name;
    }

    /**
     * 子类必须实现自己的文件序列化格式
     */
    public abstract String toFileString();
}
