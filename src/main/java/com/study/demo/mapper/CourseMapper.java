package com.study.demo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.study.demo.pojo.Course;

/**
 * 课程 MyBatis 映射器接口：通过基础注解直接编写 SQL 完成 course 表的增删改查。
 *
 * <p>@Mapper 会让 MyBatis 在启动时自动生成该接口的代理实现并注册为 Spring Bean；
 * SQL 中的 #{...} 会安全绑定方法参数或 Course 对象中的同名属性，防止 SQL 注入。
 */
@Mapper
public interface CourseMapper {

    /**
     * 查询全部课程（按 ID 升序排列）。
     *
     * @return 课程列表
     */
    @Select("SELECT id, name, category, hot, teacher_id, difficulty FROM course ORDER BY id")
    List<Course> selectAll();

    /**
     * 根据课程 ID 查询单门课程。
     *
     * @param id 课程 ID
     * @return 匹配的课程，不存在时返回 null
     */
    @Select("SELECT id, name, category, hot, teacher_id, difficulty FROM course WHERE id = #{id}")
    Course selectById(Long id);

    /**
     * 新增课程，并借助 @Options 将数据库自增生成的主键回填到 course.id 中。
     *
     * @param course 待插入的课程对象
     * @return 受影响的行数
     */
    @Insert("INSERT INTO course (name, category, hot, teacher_id, difficulty) "
            + "VALUES (#{name}, #{category}, #{hot}, #{teacherId}, #{difficulty})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Course course);

    /**
     * 根据课程 ID 更新课程信息。
     *
     * @param course 包含目标 ID 与最新字段值的课程对象
     * @return 受影响的行数（1 表示更新成功，0 表示记录不存在）
     */
    @Update("UPDATE course SET name = #{name}, category = #{category}, hot = #{hot}, "
            + "teacher_id = #{teacherId}, difficulty = #{difficulty} WHERE id = #{id}")
    int update(Course course);

    /**
     * 根据课程 ID 删除课程。
     *
     * @param id 课程 ID
     * @return 受影响的行数（1 表示删除成功，0 表示记录不存在）
     */
    @Delete("DELETE FROM course WHERE id = #{id}")
    int deleteById(Long id);
}
