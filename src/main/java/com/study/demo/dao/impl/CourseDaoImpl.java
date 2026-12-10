package com.study.demo.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.study.demo.dao.CourseDao;
import com.study.demo.pojo.Course;

/**
 * 课程真实数据库访问实现类（Dao 层）：预留给后续接入 SQLite / MySQL 等真实数据库使用。
 *
 * <p>当前阶段默认由带有 @Primary 的 {@link CourseDaoMockImpl} 提供 CSV 假数据实现；
 * 后续接入真实数据库并实现本类方法后，可将 @Primary 移到本类（或配合 @Qualifier("courseDaoImpl")）完成无感切换。
 */
@Repository // 控制反转（IoC）：同样注册到 Spring 容器，用于演示多实现类共存与后续真实数据库扩展
public class CourseDaoImpl implements CourseDao {

    private static final String NOT_IMPLEMENTED_MSG = "真实数据库（SQLite / MySQL）实现待接入";

    @Override
    public List<Course> list() {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public Course findById(Long id) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public Course insert(Course course) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public boolean update(Course course) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public Course deleteById(Long id) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }
}
