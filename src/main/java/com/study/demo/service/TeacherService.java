package com.study.demo.service;

import java.util.List;

import com.study.demo.pojo.Teacher;

/**
 * 讲师业务逻辑接口（Service 层）：定义讲师业务处理能力。
 */
public interface TeacherService {

    // 查询全部讲师
    List<Teacher> listAll();

    // 按 ID 查询单名讲师
    Teacher getById(Long id);

    // 新增讲师
    Teacher createTeacher(Teacher teacher);

    // 修改已有讲师（目标不存在返回 null）
    Teacher updateTeacher(Teacher teacher);

    // 按 ID 删除单名讲师（目标不存在返回 null）
    Teacher deleteTeacher(Long id);

    // 按 ID 列表批量删除讲师（返回实际删除的讲师列表，保持去重后的请求顺序）
    List<Teacher> deleteTeachers(List<Long> ids);
}
