package com.study.demo.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.study.demo.dao.CourseDao;
import com.study.demo.pojo.Course;
import com.study.demo.service.CourseService;

/**
 * 课程业务逻辑实现类（Service 层）：只负责处理课程业务数据，不直接操作 CSV 文件。
 */
@Service // 控制反转（IoC）：使用 Service 层专用注解，将业务实现类交给 Spring 容器创建和管理
public class CourseServiceImpl implements CourseService {

    // 依赖注入方式二（现代 Spring 推荐）：final + 构造器注入（单构造器可省略 @Autowired）
    // 当前由 CourseDaoMockImpl 上的 @Primary 指定默认注入；若改用 @Qualifier，可写在构造参数上：
    // public CourseServiceImpl(@Qualifier("courseDaoMockImpl") CourseDao courseDao)
    private final CourseDao courseDao;

    public CourseServiceImpl(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    @Override
    public List<Course> listAll() {
        return courseDao.list();
    }

    @Override
    public Course getById(Long id) {
        return courseDao.findById(id);
    }

    @Override
    public List<Course> listHotCourses() {
        // 业务处理：从 Dao 获取全量数据后，在 Service 层筛选出热门课程
        return courseDao.list().stream()
                .filter(Course::isHot)
                .toList();
    }

    @Override
    public Course createCourse(Course course) {
        Course toCreate = sanitizeCourse(null, course);
        return courseDao.insert(toCreate);
    }

    @Override
    public Course updateCourse(Course course) {
        Course cleaned = sanitizeCourse(course.getId(), course);
        boolean updated = courseDao.update(cleaned);
        return updated ? cleaned : null;
    }

    @Override
    public Course deleteCourse(Long id) {
        return courseDao.deleteById(id);
    }

    private static Course sanitizeCourse(Long id, Course course) {
        String difficulty = (course.getDifficulty() == null || course.getDifficulty().isBlank())
                ? "入门"
                : course.getDifficulty().trim();
        return new Course(
                id,
                course.getName().trim(),
                course.getCategory().trim(),
                course.isHot(),
                course.getTeacherId(),
                difficulty);
    }
}
