package com.study.demo.pojo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class ResultTests {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void successWithoutDataShouldPopulateCodeOneAndDefaultMsg() {
        Result result = Result.success();

        assertThat(result.getCode()).isEqualTo(1);
        assertThat(result.getMsg()).isEqualTo("success");
        assertThat(result.getData()).isNull();
    }

    @Test
    void successWithDataShouldPopulateCodeOneDefaultMsgAndData() {
        Map<String, Object> payload = Map.of("id", 1, "name", "Spring Boot");
        Result result = Result.success(payload);

        assertThat(result.getCode()).isEqualTo(1);
        assertThat(result.getMsg()).isEqualTo("success");
        assertThat(result.getData()).isEqualTo(payload);
    }

    @Test
    void errorShouldPopulateCodeZeroMsgAndNullData() {
        Result result = Result.error("请求参数错误");

        assertThat(result.getCode()).isEqualTo(0);
        assertThat(result.getMsg()).isEqualTo("请求参数错误");
        assertThat(result.getData()).isNull();
    }

    @Test
    void gettersAndSettersShouldWorkWithNoArgsConstructor() {
        Result result = new Result();
        result.setCode(1);
        result.setMsg("ok");
        result.setData("payload");

        assertThat(result.getCode()).isEqualTo(1);
        assertThat(result.getMsg()).isEqualTo("ok");
        assertThat(result.getData()).isEqualTo("payload");
        assertThat(result.toString()).contains("code=1", "msg='ok'", "data=payload");
    }

    @Test
    void jacksonShouldSerializeAndDeserializeResult() {
        Result original = Result.success(Map.of("courseId", 10, "hot", true));

        String json = jsonMapper.writeValueAsString(original);
        Result deserialized = jsonMapper.readValue(json, Result.class);

        assertThat(deserialized.getCode()).isEqualTo(1);
        assertThat(deserialized.getMsg()).isEqualTo("success");
        assertThat(deserialized.getData()).isEqualTo(Map.of("courseId", 10, "hot", true));

        Result errorResult = Result.error("课程不存在");
        String errorJson = jsonMapper.writeValueAsString(errorResult);
        Result deserializedError = jsonMapper.readValue(errorJson, Result.class);

        assertThat(errorJson).contains("\"data\":null");
        assertThat(deserializedError.getCode()).isEqualTo(0);
        assertThat(deserializedError.getMsg()).isEqualTo("课程不存在");
        assertThat(deserializedError.getData()).isNull();
    }
}
