package com.study.demo.pojo;

/**
 * 课程实体类（对应 courses.csv 中的每一行数据）。
 */
public class Course {

    private Long id;
    private String name;
    private String category;
    private boolean hot;
    private Long teacherId;
    private String difficulty;

    /**
     * 无参构造方法，供 Jackson 反序列化使用。
     */
    public Course() {
    }

    /**
     * 基础四参构造方法（兼容原有调用，teacherId 与 difficulty 为 null）。
     *
     * @param id       课程 ID
     * @param name     课程名称
     * @param category 课程分类
     * @param hot      是否为热门课程
     */
    public Course(Long id, String name, String category, boolean hot) {
        this(id, name, category, hot, null, null);
    }

    /**
     * 全参构造方法。
     *
     * @param id         课程 ID
     * @param name       课程名称
     * @param category   课程分类
     * @param hot        是否为热门课程
     * @param teacherId  对应讲师 ID（关联 teachers.csv 中的 id）
     * @param difficulty 课程难度（如 入门、进阶、高级）
     */
    public Course(Long id, String name, String category, boolean hot, Long teacherId, String difficulty) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.hot = hot;
        this.teacherId = teacherId;
        this.difficulty = difficulty;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isHot() {
        return hot;
    }

    public void setHot(boolean hot) {
        this.hot = hot;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public String toString() {
        return "Course{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", category='" + category + '\''
                + ", hot=" + hot
                + ", teacherId=" + teacherId
                + ", difficulty='" + difficulty + '\''
                + '}';
    }
}
