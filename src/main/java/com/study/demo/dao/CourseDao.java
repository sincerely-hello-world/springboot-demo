package com.study.demo.dao;

import java.util.List;

import com.study.demo.pojo.Course;

/**
 * 课程数据访问接口（Dao 层）：定义对课程数据的增删改查操作。
 */
public interface CourseDao {

    // 查：读取全部课程
    List<Course> list();

    // 查：根据 ID 查询单门课程（不存在返回 null）
    Course findById(Long id);

    // 增：新增课程（写入 CSV 并返回带自增 ID 的课程）
    Course insert(Course course);

    // 改：根据 ID 更新课程（更新成功返回 true，目标不存在返回 false）
    boolean update(Course course);

    // 删：根据 ID 删除课程（删除成功返回被删课程，目标不存在返回 null）
    Course deleteById(Long id);
}
