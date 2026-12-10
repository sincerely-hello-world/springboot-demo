package com.study.demo.controller;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.study.demo.pojo.Result;

/**
 * 讲师管理控制器。
 */
@RestController
public class TeachersController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeachersController.class);

    private static final List<Teacher> INITIAL_TEACHERS = List.of(
        new Teacher(1L, "张明", "首席架构师", "后端开发"),
        new Teacher(2L, "李华", "高级讲师", "编程语言"),
        new Teacher(3L, "王芳", "资深数据库专家", "数据库"),
        new Teacher(4L, "赵强", "云原生技术专家", "运维部署")
    );

    private final NavigableMap<Long, Teacher> teachers = new ConcurrentSkipListMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    public TeachersController() {
        resetTeachers();
    }

    /**
     * 重置内存讲师数据为初始状态（供构造初始化与测试隔离使用）。
     */
    void resetTeachers() {
        teachers.clear();
        for (Teacher teacher : INITIAL_TEACHERS) {
            teachers.put(teacher.id(), teacher);
        }
        idGenerator.set(INITIAL_TEACHERS.size());
    }

    /**
     * 查询全部讲师或按讲师 ID 查询单名讲师。
     *
     * @param id 可选讲师 ID
     * @return 包含讲师列表或指定讲师的统一响应结果（不存在时返回错误 Result）
     */
    @GetMapping("/teachers")
    public Result getTeachers(@RequestParam(required = false) Long id) {
        if (id == null) {
            return Result.success(List.copyOf(teachers.values()));
        }
        Teacher teacher = teachers.get(id);
        if (teacher == null) {
            return Result.error("讲师不存在，id=" + id);
        }
        return Result.success(teacher);
    }

    /**
     * 新增讲师。
     *
     * @param request 新增讲师请求体
     * @return 包含创建成功后的讲师信息或参数校验失败提示的统一响应结果
     */
    @PostMapping("/teachers")
    public Result createTeacher(@RequestBody CreateTeacherRequest request) {
        if (request == null || isBlank(request.name()) || isBlank(request.title()) || isBlank(request.specialty())) {
            return Result.error("讲师姓名、职称和擅长领域不能为空");
        }
        long id = idGenerator.incrementAndGet();
        Teacher created = new Teacher(
                id,
                request.name().trim(),
                request.title().trim(),
                request.specialty().trim());
        teachers.put(id, created);
        return Result.success(created);
    }

    /**
     * 整体替换已有讲师信息（仅接收 JSON 请求体）。
     *
     * @param teacher 替换后的完整讲师内容（必须包含 id）
     * @return 包含替换后的讲师或参数无效、目标讲师不存在提示的统一响应结果
     */
    @PutMapping("/teachers")
    public Result replaceTeacher(@RequestBody Teacher teacher) {
        if (teacher == null || teacher.id() == null
                || isBlank(teacher.name()) || isBlank(teacher.title()) || isBlank(teacher.specialty())) {
            return Result.error("讲师 ID、姓名、职称和擅长领域不能为空");
        }
        Teacher updated = new Teacher(
                teacher.id(),
                teacher.name().trim(),
                teacher.title().trim(),
                teacher.specialty().trim());
        if (teachers.replace(teacher.id(), updated) == null) {
            return Result.error("讲师不存在，id=" + teacher.id());
        }
        return Result.success(updated);
    }

    /**
     * 按查询参数删除单名讲师（id），或按查询参数列表批量删除讲师（ids）。
     *
     * @param id 单名讲师的 ID
     * @param ids 批量删除的讲师 ID 列表
     * @return 包含实际删除的讲师对象或列表，或参数无效、未找到匹配讲师提示的统一响应结果
     */
    @DeleteMapping("/teachers")
    public Result deleteTeacher(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) List<Long> ids) {
        if (id != null && ids != null) {
            return Result.error("id 和 ids 参数不能同时传入");
        }
        if (id != null) {
            Teacher removed = teachers.remove(id);
            return removed == null ? Result.error("讲师不存在，id=" + id) : Result.success(removed);
        }
        if (ids == null || ids.isEmpty() || ids.stream().anyMatch(Objects::isNull)) {
            return Result.error("请提供有效的讲师 id 或 ids 参数");
        }
        List<Teacher> removedTeachers = new ArrayList<>();
        for (Long targetId : new LinkedHashSet<>(ids)) {
            Teacher removed = teachers.remove(targetId);
            if (removed != null) {
                removedTeachers.add(removed);
            }
        }
        return removedTeachers.isEmpty() ? Result.error("未找到匹配的讲师") : Result.success(removedTeachers);
    }

    /**
     * 按路径参数删除单名讲师。
     *
     * @param id 讲师 ID
     * @return 包含被删除讲师信息或讲师不存在提示的统一响应结果
     */
    @DeleteMapping("/teachers/{id}")
    public Result deleteTeacherByPath(@PathVariable("id") Long id) {
        Teacher removed = teachers.remove(id);
        if (removed == null) {
            LOGGER.info("删除讲师失败，未找到 ID 为 {} 的讲师", id);
            return Result.error("讲师不存在，id=" + id);
        }
        LOGGER.info("已删除讲师 {}", removed);
        return Result.success(removed);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 讲师信息模型。
     */
    public record Teacher(Long id, String name, String title, String specialty) {
    }

    /**
     * 新增讲师请求体模型。
     */
    public record CreateTeacherRequest(String name, String title, String specialty) {
    }
}
