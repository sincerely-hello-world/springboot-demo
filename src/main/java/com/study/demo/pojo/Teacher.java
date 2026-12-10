package com.study.demo.pojo;

/**
 * 讲师实体类（对应 teachers.csv 中的每一行数据）。
 */
public class Teacher {

    private Long id;
    private String name;
    private String title;
    private String specialty;

    /**
     * 无参构造方法，供 Jackson 反序列化使用。
     */
    public Teacher() {
    }

    /**
     * 全参构造方法。
     *
     * @param id        讲师 ID
     * @param name      讲师姓名
     * @param title     职称
     * @param specialty 专长领域
     */
    public Teacher(Long id, String name, String title, String specialty) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.specialty = specialty;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    @Override
    public String toString() {
        return "Teacher{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", title='" + title + '\''
                + ", specialty='" + specialty + '\''
                + '}';
    }
}
