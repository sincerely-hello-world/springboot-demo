package com.study.demo.dao;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.study.demo.dao.impl.CourseDaoMockImpl;
import com.study.demo.pojo.Course;

class CourseDaoMockImplTests {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private CourseDao courseDao;

    @BeforeEach
    void setUp() throws IOException {
        csvFile = tempDir.resolve("courses.csv");
        Files.write(csvFile, List.of(
                "id,name,category,hot,teacherId,difficulty",
                "1,Spring Boot 入门与实战,后端开发,true,1,入门",
                "2,MySQL 数据库设计与优化,数据库,false,3,进阶"
        ), StandardCharsets.UTF_8);
        courseDao = new CourseDaoMockImpl(csvFile.toString());
    }

    @Test
    void listAndFindByIdShouldReadFromCsv() {
        List<Course> courses = courseDao.list();
        assertThat(courses).hasSize(2);
        assertThat(courses.get(0).getName()).isEqualTo("Spring Boot 入门与实战");
        assertThat(courses.get(0).getTeacherId()).isEqualTo(1L);
        assertThat(courses.get(0).getDifficulty()).isEqualTo("入门");
        assertThat(courses.get(1).isHot()).isFalse();

        Course found = courseDao.findById(2L);
        assertThat(found).isNotNull();
        assertThat(found.getCategory()).isEqualTo("数据库");
        assertThat(found.getTeacherId()).isEqualTo(3L);
        assertThat(found.getDifficulty()).isEqualTo("进阶");
        assertThat(courseDao.findById(99L)).isNull();
    }

    @Test
    void insertUpdateAndDeleteShouldPersistToCsvFile() throws IOException {
        Course created = courseDao.insert(new Course(null, "Redis 缓存实战", "数据库", true, null, "高级"));
        assertThat(created.getId()).isEqualTo(3L);
        assertThat(Files.readAllLines(csvFile, StandardCharsets.UTF_8)).containsExactly(
                "id,name,category,hot,teacherId,difficulty",
                "1,Spring Boot 入门与实战,后端开发,true,1,入门",
                "2,MySQL 数据库设计与优化,数据库,false,3,进阶",
                "3,Redis 缓存实战,数据库,true,,高级"
        );
        assertThat(courseDao.findById(3L).getTeacherId()).isNull();

        boolean updated = courseDao.update(new Course(2L, "MySQL 性能调优", "数据库", true, 3L, "高级"));
        assertThat(updated).isTrue();
        assertThat(courseDao.update(new Course(99L, "不存在", "测试", false, 1L, "入门"))).isFalse();
        assertThat(Files.readAllLines(csvFile, StandardCharsets.UTF_8)).containsExactly(
                "id,name,category,hot,teacherId,difficulty",
                "1,Spring Boot 入门与实战,后端开发,true,1,入门",
                "2,MySQL 性能调优,数据库,true,3,高级",
                "3,Redis 缓存实战,数据库,true,,高级"
        );

        Course removed = courseDao.deleteById(1L);
        assertThat(removed).isNotNull();
        assertThat(removed.getId()).isEqualTo(1L);
        assertThat(courseDao.deleteById(99L)).isNull();
        assertThat(Files.readAllLines(csvFile, StandardCharsets.UTF_8)).containsExactly(
                "id,name,category,hot,teacherId,difficulty",
                "2,MySQL 性能调优,数据库,true,3,高级",
                "3,Redis 缓存实战,数据库,true,,高级"
        );
    }
}
