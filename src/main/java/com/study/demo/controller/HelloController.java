package com.study.demo.controller;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.study.demo.pojo.Result;

@RestController
public class HelloController {
    @RequestMapping(path = "/hello")
    public Result hello() {
        return Result.success("hello world from controller spring");
    }

    @GetMapping("/time")
    public Result time() {
        String currentTime = ZonedDateTime.now(ZoneId.of("Asia/Shanghai"))
                .truncatedTo(ChronoUnit.SECONDS)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        return Result.success(currentTime);
    }
}
