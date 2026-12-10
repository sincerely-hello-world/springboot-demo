package com.study.demo.controller;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.study.demo.dao.impl.CourseDaoImpl;
import com.study.demo.dao.impl.CourseDaoMockImpl;
import com.study.demo.service.impl.CourseServiceImpl;

@WebMvcTest(CoursesController.class)
@Import({CourseServiceImpl.class, CourseDaoMockImpl.class, CourseDaoImpl.class})
class CoursesControllerTests {

    private static final List<String> INITIAL_CSV_LINES = List.of(
            "id,name,category,hot,teacherId,difficulty",
            "1,Spring Boot 入门与实战,后端开发,true,1,入门",
            "2,Java 核心技术进阶,编程语言,true,2,进阶",
            "3,MySQL 数据库设计与优化,数据库,false,3,进阶",
            "4,Docker 与云原生部署,运维部署,true,4,高级",
            "5,数据结构与算法基础,计算机基础,false,2,入门"
    );

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void registerCsvPath(DynamicPropertyRegistry registry) {
        registry.add("course.csv-path", () -> tempDir.resolve("courses.csv").toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws IOException {
        Files.write(tempDir.resolve("courses.csv"), INITIAL_CSV_LINES, StandardCharsets.UTF_8);
    }

    private static ResultActions expectSuccess(ResultActions actions) throws Exception {
        return actions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("success"));
    }

    private static void expectError(ResultActions actions, String expectedMsg) throws Exception {
        actions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value(expectedMsg))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void getCoursesShouldReturnAllCourses() throws Exception {
        expectSuccess(mockMvc.perform(get("/courses")))
                .andExpect(jsonPath("$.data.length()").value(5))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Spring Boot 入门与实战"))
                .andExpect(jsonPath("$.data[0].category").value("后端开发"))
                .andExpect(jsonPath("$.data[0].hot").value(true))
                .andExpect(jsonPath("$.data[0].teacherId").value(1))
                .andExpect(jsonPath("$.data[0].difficulty").value("入门"));
    }

    @Test
    void getCourseByIdShouldReturnCourseOrErrorResult() throws Exception {
        expectSuccess(mockMvc.perform(get("/courses").param("id", "1")))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Spring Boot 入门与实战"))
                .andExpect(jsonPath("$.data.category").value("后端开发"))
                .andExpect(jsonPath("$.data.hot").value(true))
                .andExpect(jsonPath("$.data.teacherId").value(1))
                .andExpect(jsonPath("$.data.difficulty").value("入门"));

        expectError(mockMvc.perform(get("/courses").param("id", "999")), "课程不存在，id=999");
    }

    @Test
    void getHotCoursesShouldReturnOnlyHotCourses() throws Exception {
        expectSuccess(mockMvc.perform(get("/courses/hot")))
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[*].hot", everyItem(is(true))));
    }

    @Test
    void postCoursesShouldCreateCourse() throws Exception {
        expectSuccess(mockMvc.perform(post("/courses")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Redis 缓存实战","category":"数据库","hot":true}
                                """)))
                .andExpect(jsonPath("$.data.id").value(6))
                .andExpect(jsonPath("$.data.name").value("Redis 缓存实战"))
                .andExpect(jsonPath("$.data.category").value("数据库"))
                .andExpect(jsonPath("$.data.hot").value(true))
                .andExpect(jsonPath("$.data.teacherId").value(nullValue()))
                .andExpect(jsonPath("$.data.difficulty").value("入门"));

        expectSuccess(mockMvc.perform(post("/courses")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Kubernetes 容器编排","category":"运维部署","hot":true,"teacherId":4,"difficulty":"高级"}
                                """)))
                .andExpect(jsonPath("$.data.id").value(7))
                .andExpect(jsonPath("$.data.name").value("Kubernetes 容器编排"))
                .andExpect(jsonPath("$.data.teacherId").value(4))
                .andExpect(jsonPath("$.data.difficulty").value("高级"));

        expectSuccess(mockMvc.perform(get("/courses")))
                .andExpect(jsonPath("$.data.length()").value(7));

        expectSuccess(mockMvc.perform(get("/courses/hot")))
                .andExpect(jsonPath("$.data.length()").value(5));

        expectError(mockMvc.perform(post("/courses")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"   ","category":"数据库","hot":false}
                                """)),
                "课程名称和分类不能为空");
    }

    @Test
    void putCoursesShouldReplaceExistingCourse() throws Exception {
        expectSuccess(mockMvc.perform(put("/courses")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"name":"Spring Boot 深度实践","category":"后端架构","hot":false,"teacherId":2,"difficulty":"高级"}
                                """)))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Spring Boot 深度实践"))
                .andExpect(jsonPath("$.data.category").value("后端架构"))
                .andExpect(jsonPath("$.data.hot").value(false))
                .andExpect(jsonPath("$.data.teacherId").value(2))
                .andExpect(jsonPath("$.data.difficulty").value("高级"));

        expectSuccess(mockMvc.perform(get("/courses").param("id", "1")))
                .andExpect(jsonPath("$.data.name").value("Spring Boot 深度实践"))
                .andExpect(jsonPath("$.data.category").value("后端架构"))
                .andExpect(jsonPath("$.data.hot").value(false))
                .andExpect(jsonPath("$.data.teacherId").value(2))
                .andExpect(jsonPath("$.data.difficulty").value("高级"));

        expectSuccess(mockMvc.perform(get("/courses/hot")))
                .andExpect(jsonPath("$.data.length()").value(2));

        expectSuccess(mockMvc.perform(put("/courses").param("id", "2")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Java 25 核心实战","category":"编程语言","hot":true}
                                """)))
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.name").value("Java 25 核心实战"));

        expectError(mockMvc.perform(put("/courses")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":999,"name":"不存在的课程","category":"测试","hot":false}
                                """)),
                "课程不存在，id=999");

        expectError(mockMvc.perform(put("/courses")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"缺少ID","category":"测试","hot":false}
                                """)),
                "课程 ID、名称和分类不能为空");

        expectError(mockMvc.perform(put("/courses").param("id", "1")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":2,"name":"ID冲突","category":"测试","hot":false}
                                """)),
                "请求参数中的课程 ID 与请求体中的 ID 不一致");
    }

    @Test
    void deleteCoursesShouldRemoveExistingCourse() throws Exception {
        expectSuccess(mockMvc.perform(delete("/courses").param("id", "1")))
                .andExpect(jsonPath("$.data.id").value(1));

        expectError(mockMvc.perform(get("/courses").param("id", "1")), "课程不存在，id=1");

        expectSuccess(mockMvc.perform(get("/courses")))
                .andExpect(jsonPath("$.data.length()").value(4));

        expectError(mockMvc.perform(delete("/courses").param("id", "999")), "课程不存在，id=999");

        mockMvc.perform(delete("/courses"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postHotCoursesShouldBeMethodNotAllowed() throws Exception {
        mockMvc.perform(post("/courses/hot"))
                .andExpect(status().isMethodNotAllowed());
    }
}
