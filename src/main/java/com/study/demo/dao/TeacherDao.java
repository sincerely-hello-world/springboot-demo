package com.study.demo.dao;

import java.util.List;

import com.study.demo.pojo.Teacher;

/**
 * 讲师数据访问接口（Dao 层）：定义对讲师数据的增删改查操作。
 */
public interface TeacherDao {

    // 查：读取全部讲师
    List<Teacher> list();

    // 查：根据 ID 查询单名讲师（不存在返回 null）
    Teacher findById(Long id);

    // 增：新增讲师（写入 CSV 并返回带自增 ID 的讲师）
    Teacher insert(Teacher teacher);

    // 改：根据 ID 更新讲师（更新成功返回 true，目标不存在返回 false）
    boolean update(Teacher teacher);

    // 删：根据 ID 删除讲师（删除成功返回被删讲师，目标不存在返回 null）
    Teacher deleteById(Long id);
}
