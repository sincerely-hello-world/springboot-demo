package com.study.demo.service;

import java.util.List;

import com.study.demo.pojo.Course;

/**
 * 课程业务逻辑接口（Service 层）：定义课程业务处理能力。
 */
public interface CourseService {

    // 查询全部课程
    List<Course> listAll();

    // 按 ID 查询单门课程
    Course getById(Long id);

    // 查询热门课程（业务过滤）
    List<Course> listHotCourses();

    // 新增课程
    Course createCourse(Course course);

    // 修改已有课程（目标不存在返回 null）
    Course updateCourse(Course course);

    // 删除指定课程（目标不存在返回 null）
    Course deleteCourse(Long id);
}
