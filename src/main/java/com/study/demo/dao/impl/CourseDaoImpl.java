package com.study.demo.dao.impl;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.study.demo.dao.CourseDao;
import com.study.demo.mapper.CourseMapper;
import com.study.demo.pojo.Course;

/**
 * 课程 MySQL 数据库访问实现类（Dao 层）：基于 MyBatis {@link CourseMapper} 完成 course 表的增删改查。
 *
 * <p>通过 @Primary 声明为当前主选的 {@link CourseDao} Bean，使得 Service 与 Controller 层无需任何修改即可从 CSV 切换到 MySQL。
 */
@Primary // 多 Bean 优先级注解：优先注入真实的 MySQL 数据库实现，避免与 CourseDaoMockImpl 冲突
@Repository // 控制反转（IoC）：注册为 Dao 层 Bean
public class CourseDaoImpl implements CourseDao {

    private final CourseMapper courseMapper;

    public CourseDaoImpl(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    @Override
    public List<Course> list() {
        return courseMapper.selectAll();
    }

    @Override
    public Course findById(Long id) {
        if (id == null) {
            return null;
        }
        return courseMapper.selectById(id);
    }

    @Override
    public Course insert(Course course) {
        courseMapper.insert(course);
        return course;
    }

    @Override
    public boolean update(Course course) {
        if (course == null || course.getId() == null) {
            return false;
        }
        return courseMapper.update(course) > 0;
    }

    @Override
    public Course deleteById(Long id) {
        if (id == null) {
            return null;
        }
        Course existing = courseMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        courseMapper.deleteById(id);
        return existing;
    }
}
