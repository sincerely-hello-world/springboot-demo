package com.study.demo.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.study.demo.pojo.Course;
import com.study.demo.pojo.Result;
import com.study.demo.service.CourseService;

/**
 * 课程管理控制器（Controller 层）：只负责接收 HTTP 请求、做基础参数校验并返回统一响应。
 */
@RestController
@RequestMapping("/courses")
public class CoursesController {

    // 依赖注入方式二（现代 Spring 推荐）：final + 构造器注入（结合面向接口编程）
    // 类中只有一个构造方法时，@Autowired 可以省略，Spring 会自动通过该构造器注入依赖
    private final CourseService courseService;

    public CoursesController(CourseService courseService) {
        this.courseService = courseService;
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
            return Result.success(courseService.listAll());
        }
        Course course = courseService.getById(id);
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
        return Result.success(courseService.listHotCourses());
    }

    /**
     * 新增课程。
     *
     * @param request 新增课程请求体
     * @return 包含创建成功后的课程信息或参数校验失败提示的统一响应结果
     */
    @PostMapping
    public Result createCourse(@RequestBody Course request) {
        if (request == null || isBlank(request.getName()) || isBlank(request.getCategory())) {
            return Result.error("课程名称和分类不能为空");
        }
        Course created = courseService.createCourse(request);
        return Result.success(created);
    }

    /**
     * 整体替换已有课程信息。
     *
     * @param id     可选查询参数中的课程 ID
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
        if (id != null && course.getId() != null && !id.equals(course.getId())) {
            return Result.error("请求参数中的课程 ID 与请求体中的 ID 不一致");
        }
        Long targetId = id != null ? id : course.getId();
        if (targetId == null || isBlank(course.getName()) || isBlank(course.getCategory())) {
            return Result.error("课程 ID、名称和分类不能为空");
        }
        Course toUpdate = new Course(
                targetId,
                course.getName(),
                course.getCategory(),
                course.isHot(),
                course.getTeacherId(),
                course.getDifficulty());
        Course updated = courseService.updateCourse(toUpdate);
        if (updated == null) {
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
        Course removed = courseService.deleteCourse(id);
        if (removed == null) {
            return Result.error("课程不存在，id=" + id);
        }
        return Result.success(removed);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
