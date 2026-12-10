package com.study.demo.dao.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.study.demo.dao.CourseDao;
import com.study.demo.pojo.Course;

/**
 * 课程假数据访问实现类（Dao 层）：使用读写 courses.csv 模拟数据库 CURD 操作。
 *
 * <p>当同一接口 CourseDao 有多个实现类（CourseDaoMockImpl、CourseDaoImpl）时，
 * 使用 @Primary 指定优先注入当前假数据实现；后续切换真实数据库时，只需将 @Primary 移至 CourseDaoImpl 即可。
 */
@Primary // 多 Bean 优先级注解：当前阶段优先注入这个 CSV 假数据实现，避免单 Bean 注入冲突报错
@Repository // 控制反转（IoC）：使用 Dao 层专用注解，将数据访问实现类交给 Spring 容器创建和管理
public class CourseDaoMockImpl implements CourseDao {

    private static final String CSV_HEADER = "id,name,category,hot,teacherId,difficulty";

    private final Path csvPath;

    public CourseDaoMockImpl(@Value("${course.csv-path:src/main/resources/courses.csv}") String csvFilePath) {
        this.csvPath = Path.of(csvFilePath);
    }

    @Override
    public synchronized List<Course> list() {
        if (Files.notExists(csvPath)) {
            return new ArrayList<>();
        }
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            List<Course> courses = new ArrayList<>();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || CSV_HEADER.equals(trimmed)) {
                    continue;
                }
                String[] parts = trimmed.split(",", -1);
                if (parts.length < 4) {
                    continue;
                }
                Long id = Long.parseLong(parts[0].trim());
                String name = parts[1].trim();
                String category = parts[2].trim();
                boolean hot = Boolean.parseBoolean(parts[3].trim());
                Long teacherId = (parts.length > 4 && !parts[4].trim().isEmpty())
                        ? Long.parseLong(parts[4].trim())
                        : null;
                String difficulty = (parts.length > 5 && !parts[5].trim().isEmpty())
                        ? parts[5].trim()
                        : null;
                courses.add(new Course(id, name, category, hot, teacherId, difficulty));
            }
            return courses;
        } catch (IOException e) {
            throw new RuntimeException("读写课程 CSV 文件失败: " + csvPath, e);
        }
    }

    @Override
    public synchronized Course findById(Long id) {
        if (id == null) {
            return null;
        }
        for (Course course : list()) {
            if (id.equals(course.getId())) {
                return course;
            }
        }
        return null;
    }

    @Override
    public synchronized Course insert(Course course) {
        List<Course> courses = list();
        long nextId = courses.stream()
                .mapToLong(Course::getId)
                .max()
                .orElse(0L) + 1;
        Course created = new Course(
                nextId,
                course.getName(),
                course.getCategory(),
                course.isHot(),
                course.getTeacherId(),
                course.getDifficulty());
        course.setId(nextId);
        courses.add(created);
        writeAll(courses);
        return created;
    }

    @Override
    public synchronized boolean update(Course course) {
        if (course == null || course.getId() == null) {
            return false;
        }
        List<Course> courses = list();
        for (int i = 0; i < courses.size(); i++) {
            if (course.getId().equals(courses.get(i).getId())) {
                courses.set(i, course);
                writeAll(courses);
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized Course deleteById(Long id) {
        if (id == null) {
            return null;
        }
        List<Course> courses = list();
        for (int i = 0; i < courses.size(); i++) {
            if (id.equals(courses.get(i).getId())) {
                Course removed = courses.remove(i);
                writeAll(courses);
                return removed;
            }
        }
        return null;
    }

    private void writeAll(List<Course> courses) {
        try {
            if (csvPath.getParent() != null) {
                Files.createDirectories(csvPath.getParent());
            }
            List<String> lines = new ArrayList<>();
            lines.add(CSV_HEADER);
            for (Course course : courses) {
                String teacherIdCol = course.getTeacherId() == null ? "" : String.valueOf(course.getTeacherId());
                String difficultyCol = course.getDifficulty() == null ? "" : course.getDifficulty();
                lines.add(course.getId()
                        + "," + course.getName()
                        + "," + course.getCategory()
                        + "," + course.isHot()
                        + "," + teacherIdCol
                        + "," + difficultyCol);
            }
            Files.write(csvPath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("读写课程 CSV 文件失败: " + csvPath, e);
        }
    }
}
