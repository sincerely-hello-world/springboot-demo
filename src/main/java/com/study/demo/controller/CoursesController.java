package com.study.demo.controller;

import java.util.List;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.study.demo.pojo.Result;

/**
 * 课程管理控制器，在 /courses 路径上提供课程的增删改查接口，并提供热门课程查询接口。
 */
@RestController
@RequestMapping("/courses")
public class CoursesController {

    private static final List<Course> INITIAL_COURSES = List.of(
        new Course(1L, "Spring Boot 入门与实战", "后端开发", true),
        new Course(2L, "Java 核心技术进阶", "编程语言", true),
        new Course(3L, "MySQL 数据库设计与优化", "数据库", false),
        new Course(4L, "Docker 与云原生部署", "运维部署", true),
        new Course(5L, "数据结构与算法基础", "计算机基础", false)
    );

    private final NavigableMap<Long, Course> courses = new ConcurrentSkipListMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    public CoursesController() {
        resetCourses();
    }

    /**
     * 重置内存课程数据为初始状态（供构造初始化与测试隔离使用）。
     */
    void resetCourses() {
        courses.clear();
        for (Course course : INITIAL_COURSES) {
            courses.put(course.id(), course);
        }
        idGenerator.set(5L);
    }

    /**
     * 查询全部课程或按课程 ID 查询单门课程。
     *
     * @param id 可选课程 ID
     * @return 包含课程列表或指定课程的统一响应结果（不存在时返回错误 Result）
     */
    @GetMapping
    public Result getCourses(@RequestParam(required = false) Long id) {
        if (id == null) {
            return Result.success(List.copyOf(courses.values()));
        }
        Course course = courses.get(id);
        if (course == null) {
            return Result.error("课程不存在，id=" + id);
        }
        return Result.success(course);
    }

    /**
     * 查询热门课程列表。
     *
     * @return 包含热门课程列表的统一响应结果
     */
    @GetMapping("/hot")
    public Result getHotCourses() {
        List<Course> hotCourses = courses.values().stream()
                .filter(Course::hot)
                .toList();
        return Result.success(hotCourses);
    }

    /**
     * 新增课程。
     *
     * @param request 新增课程请求体
     * @return 包含创建成功后的课程信息或参数校验失败提示的统一响应结果
     */
    @PostMapping
    public Result createCourse(@RequestBody CreateCourseRequest request) {
        if (request == null || isBlank(request.name()) || isBlank(request.category())) {
            return Result.error("课程名称和分类不能为空");
        }
        long id = idGenerator.incrementAndGet();
        Course created = new Course(id, request.name().trim(), request.category().trim(), request.hot());
        courses.put(id, created);
        return Result.success(created);
    }

    /**
     * 整体替换已有课程信息。
     *
     * @param id 可选查询参数中的课程 ID
     * @param course 替换后的完整课程内容
     * @return 包含替换后的课程或参数无效、目标课程不存在提示的统一响应结果
     */
    @PutMapping
    public Result replaceCourse(
            @RequestParam(required = false) Long id,
            @RequestBody Course course) {
        if (course == null) {
            return Result.error("课程信息不能为空");
        }
        if (id != null && course.id() != null && !id.equals(course.id())) {
            return Result.error("请求参数中的课程 ID 与请求体中的 ID 不一致");
        }
        Long targetId = id != null ? id : course.id();
        if (targetId == null || isBlank(course.name()) || isBlank(course.category())) {
            return Result.error("课程 ID、名称和分类不能为空");
        }
        Course updated = new Course(targetId, course.name().trim(), course.category().trim(), course.hot());
        if (courses.replace(targetId, updated) == null) {
            return Result.error("课程不存在，id=" + targetId);
        }
        return Result.success(updated);
    }

    /**
     * 根据课程 ID 删除课程。
     *
     * @param id 课程 ID
     * @return 包含被删除的课程信息或课程不存在提示的统一响应结果
     */
    @DeleteMapping
    public Result deleteCourse(@RequestParam Long id) {
        Course removed = courses.remove(id);
        if (removed == null) {
            return Result.error("课程不存在，id=" + id);
        }
        return Result.success(removed);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 课程信息模型。
     */
    public record Course(Long id, String name, String category, boolean hot) {
    }

    /**
     * 新增课程请求体模型。
     */
    public record CreateCourseRequest(String name, String category, boolean hot) {
    }
}
