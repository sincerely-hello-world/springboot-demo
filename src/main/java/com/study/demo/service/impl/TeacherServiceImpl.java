package com.study.demo.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import org.springframework.stereotype.Service;

import com.study.demo.dao.TeacherDao;
import com.study.demo.pojo.Teacher;
import com.study.demo.service.TeacherService;

/**
 * 讲师业务逻辑实现类（Service 层）：只负责处理讲师业务数据，不直接操作 CSV 文件。
 */
@Service // 控制反转（IoC）：使用 Service 层专用注解，将业务实现类交给 Spring 容器创建和管理
public class TeacherServiceImpl implements TeacherService {

    // 依赖注入方式二（现代 Spring 推荐）：final + 构造器注入（面向接口编程）
    private final TeacherDao teacherDao;

    public TeacherServiceImpl(TeacherDao teacherDao) {
        this.teacherDao = teacherDao;
    }

    @Override
    public List<Teacher> listAll() {
        return teacherDao.list();
    }

    @Override
    public Teacher getById(Long id) {
        return teacherDao.findById(id);
    }

    @Override
    public Teacher createTeacher(Teacher teacher) {
        Teacher toCreate = sanitizeTeacher(null, teacher);
        return teacherDao.insert(toCreate);
    }

    @Override
    public Teacher updateTeacher(Teacher teacher) {
        Teacher cleaned = sanitizeTeacher(teacher.getId(), teacher);
        boolean updated = teacherDao.update(cleaned);
        return updated ? cleaned : null;
    }

    @Override
    public Teacher deleteTeacher(Long id) {
        return teacherDao.deleteById(id);
    }

    @Override
    public List<Teacher> deleteTeachers(List<Long> ids) {
        List<Teacher> removedTeachers = new ArrayList<>();
        for (Long targetId : new LinkedHashSet<>(ids)) {
            Teacher removed = teacherDao.deleteById(targetId);
            if (removed != null) {
                removedTeachers.add(removed);
            }
        }
        return removedTeachers;
    }

    private static Teacher sanitizeTeacher(Long id, Teacher teacher) {
        return new Teacher(
                id,
                teacher.getName().trim(),
                teacher.getTitle().trim(),
                teacher.getSpecialty().trim());
    }
}
