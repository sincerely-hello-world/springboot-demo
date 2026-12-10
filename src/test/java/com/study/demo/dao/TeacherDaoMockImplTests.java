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

import com.study.demo.dao.impl.TeacherDaoMockImpl;
import com.study.demo.pojo.Teacher;

class TeacherDaoMockImplTests {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private TeacherDao teacherDao;

    @BeforeEach
    void setUp() throws IOException {
        csvFile = tempDir.resolve("teachers.csv");
        Files.write(csvFile, List.of(
                "id,name,title,specialty",
                "1,张明,首席架构师,后端开发",
                "2,李华,高级讲师,编程语言"
        ), StandardCharsets.UTF_8);
        teacherDao = new TeacherDaoMockImpl(csvFile.toString());
    }

    @Test
    void listAndFindByIdShouldReadFromCsv() {
        List<Teacher> teachers = teacherDao.list();
        assertThat(teachers).hasSize(2);
        assertThat(teachers.get(0).getName()).isEqualTo("张明");
        assertThat(teachers.get(1).getTitle()).isEqualTo("高级讲师");

        Teacher found = teacherDao.findById(2L);
        assertThat(found).isNotNull();
        assertThat(found.getSpecialty()).isEqualTo("编程语言");
        assertThat(teacherDao.findById(99L)).isNull();
    }

    @Test
    void insertUpdateAndDeleteShouldPersistToCsvFile() throws IOException {
        Teacher created = teacherDao.insert(new Teacher(null, "王芳", "资深数据库专家", "数据库"));
        assertThat(created.getId()).isEqualTo(3L);
        assertThat(Files.readAllLines(csvFile, StandardCharsets.UTF_8)).containsExactly(
                "id,name,title,specialty",
                "1,张明,首席架构师,后端开发",
                "2,李华,高级讲师,编程语言",
                "3,王芳,资深数据库专家,数据库"
        );

        boolean updated = teacherDao.update(new Teacher(2L, "李华", "Java 首席讲师", "JVM 性能调优"));
        assertThat(updated).isTrue();
        assertThat(teacherDao.update(new Teacher(99L, "不存在", "讲师", "测试"))).isFalse();
        assertThat(Files.readAllLines(csvFile, StandardCharsets.UTF_8)).containsExactly(
                "id,name,title,specialty",
                "1,张明,首席架构师,后端开发",
                "2,李华,Java 首席讲师,JVM 性能调优",
                "3,王芳,资深数据库专家,数据库"
        );

        Teacher removed = teacherDao.deleteById(1L);
        assertThat(removed).isNotNull();
        assertThat(removed.getId()).isEqualTo(1L);
        assertThat(teacherDao.deleteById(99L)).isNull();
        assertThat(Files.readAllLines(csvFile, StandardCharsets.UTF_8)).containsExactly(
                "id,name,title,specialty",
                "2,李华,Java 首席讲师,JVM 性能调优",
                "3,王芳,资深数据库专家,数据库"
        );
    }
}
