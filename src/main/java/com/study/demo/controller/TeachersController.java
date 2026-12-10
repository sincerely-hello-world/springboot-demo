package com.study.demo.controller;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.study.demo.pojo.Result;
import com.study.demo.pojo.Teacher;
import com.study.demo.service.TeacherService;

/**
 * 讲师管理控制器（Controller 层）：只负责接收 HTTP 请求、做基础参数校验并返回统一响应。
 */
@RestController
@RequestMapping("/teachers")
public class TeachersController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeachersController.class);

    // 依赖注入方式二（现代 Spring 推荐）：final + 构造器注入（面向接口编程）
    private final TeacherService teacherService;

    public TeachersController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    /**
     * 查询全部讲师或按讲师 ID 查询单名讲师。
     *
     * @param id 可选讲师 ID
     * @return 包含讲师列表或指定讲师的统一响应结果（不存在时返回错误 Result）
     */
    @GetMapping
    public Result getTeachers(@RequestParam(required = false) Long id) {
        if (id == null) {
            return Result.success(teacherService.listAll());
        }
        Teacher teacher = teacherService.getById(id);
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
    @PostMapping
    public Result createTeacher(@RequestBody Teacher request) {
        if (request == null || isBlank(request.getName())
                || isBlank(request.getTitle()) || isBlank(request.getSpecialty())) {
            return Result.error("讲师姓名、职称和擅长领域不能为空");
        }
        Teacher created = teacherService.createTeacher(request);
        return Result.success(created);
    }

    /**
     * 整体替换已有讲师信息（仅接收 JSON 请求体）。
     *
     * @param teacher 替换后的完整讲师内容（必须包含 id）
     * @return 包含替换后的讲师或参数无效、目标讲师不存在提示的统一响应结果
     */
    @PutMapping
    public Result replaceTeacher(@RequestBody Teacher teacher) {
        if (teacher == null || teacher.getId() == null
                || isBlank(teacher.getName()) || isBlank(teacher.getTitle()) || isBlank(teacher.getSpecialty())) {
            return Result.error("讲师 ID、姓名、职称和擅长领域不能为空");
        }
        Teacher updated = teacherService.updateTeacher(teacher);
        if (updated == null) {
            return Result.error("讲师不存在，id=" + teacher.getId());
        }
        return Result.success(updated);
    }

    /**
     * 按查询参数删除单名讲师（id），或按查询参数列表批量删除讲师（ids）。
     *
     * @param id  单名讲师的 ID
     * @param ids 批量删除的讲师 ID 列表
     * @return 包含实际删除的讲师对象或列表，或参数无效、未找到匹配讲师提示的统一响应结果
     */
    @DeleteMapping
    public Result deleteTeacher(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) List<Long> ids) {
        if (id != null && ids != null) {
            return Result.error("id 和 ids 参数不能同时传入");
        }
        if (id != null) {
            Teacher removed = teacherService.deleteTeacher(id);
            return removed == null ? Result.error("讲师不存在，id=" + id) : Result.success(removed);
        }
        if (ids == null || ids.isEmpty() || ids.stream().anyMatch(Objects::isNull)) {
            return Result.error("请提供有效的讲师 id 或 ids 参数");
        }
        List<Teacher> removedTeachers = teacherService.deleteTeachers(ids);
        return removedTeachers.isEmpty() ? Result.error("未找到匹配的讲师") : Result.success(removedTeachers);
    }

    /**
     * 按路径参数删除单名讲师。
     *
     * @param id 讲师 ID
     * @return 包含被删除讲师信息或讲师不存在提示的统一响应结果
     */
    @DeleteMapping("/{id}")
    public Result deleteTeacherByPath(@PathVariable("id") Long id) {
        Teacher removed = teacherService.deleteTeacher(id);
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
}
