package com.study.demo.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.study.demo.dao.TeacherDao;
import com.study.demo.pojo.Teacher;

/**
 * 讲师真实数据库访问实现类（Dao 层）：预留给后续接入 SQLite / MySQL 等真实数据库使用。
 */
@Repository // 控制反转（IoC）：同样注册到 Spring 容器，预留给后续真实数据库实现
public class TeacherDaoImpl implements TeacherDao {

    private static final String NOT_IMPLEMENTED_MSG = "真实数据库（SQLite / MySQL）实现待接入";

    @Override
    public List<Teacher> list() {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public Teacher findById(Long id) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public Teacher insert(Teacher teacher) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public boolean update(Teacher teacher) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }

    @Override
    public Teacher deleteById(Long id) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED_MSG);
    }
}
