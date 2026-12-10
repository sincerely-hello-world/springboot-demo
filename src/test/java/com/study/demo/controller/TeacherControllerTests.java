package com.study.demo.controller;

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

import com.study.demo.dao.impl.TeacherDaoImpl;
import com.study.demo.dao.impl.TeacherDaoMockImpl;
import com.study.demo.service.impl.TeacherServiceImpl;

@WebMvcTest(TeachersController.class)
@Import({TeacherServiceImpl.class, TeacherDaoMockImpl.class, TeacherDaoImpl.class})
class TeacherControllerTests {

    private static final List<String> INITIAL_CSV_LINES = List.of(
            "id,name,title,specialty",
            "1,张明,首席架构师,后端开发",
            "2,李华,高级讲师,编程语言",
            "3,王芳,资深数据库专家,数据库",
            "4,赵强,云原生技术专家,运维部署"
    );

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void registerCsvPath(DynamicPropertyRegistry registry) {
        registry.add("teacher.csv-path", () -> tempDir.resolve("teachers.csv").toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws IOException {
        Files.write(tempDir.resolve("teachers.csv"), INITIAL_CSV_LINES, StandardCharsets.UTF_8);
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
    void getTeachersShouldReturnAllTeachers() throws Exception {
        expectSuccess(mockMvc.perform(get("/teachers")))
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("张明"))
                .andExpect(jsonPath("$.data[0].title").value("首席架构师"))
                .andExpect(jsonPath("$.data[0].specialty").value("后端开发"));
    }

    @Test
    void getTeacherByIdShouldReturnTeacherOrErrorResult() throws Exception {
        expectSuccess(mockMvc.perform(get("/teachers").param("id", "1")))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("张明"))
                .andExpect(jsonPath("$.data.title").value("首席架构师"))
                .andExpect(jsonPath("$.data.specialty").value("后端开发"));

        expectError(mockMvc.perform(get("/teachers").param("id", "999")), "讲师不存在，id=999");
    }

    @Test
    void postTeachersShouldCreateTeacher() throws Exception {
        expectSuccess(mockMvc.perform(post("/teachers")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"陈晨","title":"算法讲师","specialty":"计算机基础"}
                                """)))
                .andExpect(jsonPath("$.data.id").value(5))
                .andExpect(jsonPath("$.data.name").value("陈晨"))
                .andExpect(jsonPath("$.data.title").value("算法讲师"))
                .andExpect(jsonPath("$.data.specialty").value("计算机基础"));

        expectSuccess(mockMvc.perform(get("/teachers")))
                .andExpect(jsonPath("$.data.length()").value(5));

        expectError(mockMvc.perform(post("/teachers")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"   ","title":"算法讲师","specialty":"计算机基础"}
                                """)),
                "讲师姓名、职称和擅长领域不能为空");
    }

    @Test
    void putTeachersShouldReplaceExistingTeacher() throws Exception {
        expectSuccess(mockMvc.perform(put("/teachers")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"name":"张明","title":"资深架构总监","specialty":"微服务架构"}
                                """)))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("张明"))
                .andExpect(jsonPath("$.data.title").value("资深架构总监"))
                .andExpect(jsonPath("$.data.specialty").value("微服务架构"));

        expectSuccess(mockMvc.perform(get("/teachers").param("id", "1")))
                .andExpect(jsonPath("$.data.title").value("资深架构总监"))
                .andExpect(jsonPath("$.data.specialty").value("微服务架构"));

        expectError(mockMvc.perform(put("/teachers")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":999,"name":"不存在","title":"讲师","specialty":"测试"}
                                """)),
                "讲师不存在，id=999");

        expectError(mockMvc.perform(put("/teachers")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"缺少ID","title":"讲师","specialty":"测试"}
                                """)),
                "讲师 ID、姓名、职称和擅长领域不能为空");

        expectError(mockMvc.perform(put("/teachers").param("id", "2")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"李华","title":"Java 首席讲师","specialty":"JVM 性能调优"}
                                """)),
                "讲师 ID、姓名、职称和擅长领域不能为空");

        expectError(mockMvc.perform(put("/teachers")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"name":"   ","title":"讲师","specialty":"测试"}
                                """)),
                "讲师 ID、姓名、职称和擅长领域不能为空");
    }

    @Test
    void deleteTeacherByPathShouldRemoveExistingTeacher() throws Exception {
        expectSuccess(mockMvc.perform(delete("/teachers/{id}", 1)))
                .andExpect(jsonPath("$.data.id").value(1));

        expectError(mockMvc.perform(get("/teachers").param("id", "1")), "讲师不存在，id=1");

        expectError(mockMvc.perform(delete("/teachers/{id}", 1)), "讲师不存在，id=1");
    }

    @Test
    void deleteTeachersShouldRemoveExistingTeacher() throws Exception {
        expectSuccess(mockMvc.perform(delete("/teachers").param("id", "1")))
                .andExpect(jsonPath("$.data.id").value(1));

        expectError(mockMvc.perform(get("/teachers").param("id", "1")), "讲师不存在，id=1");

        expectSuccess(mockMvc.perform(get("/teachers")))
                .andExpect(jsonPath("$.data.length()").value(3));

        expectError(mockMvc.perform(delete("/teachers").param("id", "999")), "讲师不存在，id=999");

        expectError(mockMvc.perform(delete("/teachers")), "请提供有效的讲师 id 或 ids 参数");
    }

    @Test
    void deleteTeachersShouldReturnOnlyRemovedTeachersInRequestOrder() throws Exception {
        expectSuccess(mockMvc.perform(delete("/teachers").param("ids", "3,999,1,3")))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value(3))
                .andExpect(jsonPath("$.data[1].id").value(1));

        expectSuccess(mockMvc.perform(delete("/teachers").param("ids", "4", "2")))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value(4))
                .andExpect(jsonPath("$.data[1].id").value(2));

        expectError(mockMvc.perform(delete("/teachers").param("ids", "3,1")), "未找到匹配的讲师");
    }

    @Test
    void deleteTeachersShouldValidateQueryParamsBeforeRemovingAnyTeacher() throws Exception {
        expectError(mockMvc.perform(delete("/teachers").param("ids", "")), "请提供有效的讲师 id 或 ids 参数");

        mockMvc.perform(delete("/teachers").param("ids", "1,abc"))
                .andExpect(status().isBadRequest());

        expectError(mockMvc.perform(delete("/teachers").param("id", "1").param("ids", "2")),
                "id 和 ids 参数不能同时传入");

        expectSuccess(mockMvc.perform(get("/teachers")))
                .andExpect(jsonPath("$.data.length()").value(4));
    }
}
