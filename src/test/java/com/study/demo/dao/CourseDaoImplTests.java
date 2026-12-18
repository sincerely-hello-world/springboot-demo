package com.study.demo.dao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.study.demo.dao.impl.CourseDaoImpl;
import com.study.demo.pojo.Course;

@SpringBootTest
@Transactional
class CourseDaoImplTests {

    @Autowired
    private CourseDao courseDao;

    @Test
    void listAndFindByIdShouldReadSeededCoursesFromMysql() {
        assertThat(courseDao).isInstanceOf(CourseDaoImpl.class);

        List<Course> courses = courseDao.list();
        assertThat(courses).hasSizeGreaterThanOrEqualTo(5);

        Course first = courseDao.findById(1L);
        assertThat(first).isNotNull();
        assertThat(first.getName()).isEqualTo("Spring Boot 入门与实战");
        assertThat(first.getCategory()).isEqualTo("后端开发");
        assertThat(first.isHot()).isTrue();
        assertThat(first.getTeacherId()).isEqualTo(1L);
        assertThat(first.getDifficulty()).isEqualTo("入门");

        assertThat(courseDao.findById(999999L)).isNull();
    }

    @Test
    void insertUpdateAndDeleteShouldPersistToMysql() {
        Course created = courseDao.insert(new Course(null, "MyBatis 持久层入门", "后端开发", true, null, "入门"));
        assertThat(created.getId()).isNotNull().isPositive();

        Course inserted = courseDao.findById(created.getId());
        assertThat(inserted).isNotNull();
        assertThat(inserted.getName()).isEqualTo("MyBatis 持久层入门");
        assertThat(inserted.getCategory()).isEqualTo("后端开发");
        assertThat(inserted.isHot()).isTrue();
        assertThat(inserted.getTeacherId()).isNull();
        assertThat(inserted.getDifficulty()).isEqualTo("入门");

        Course toUpdate = new Course(created.getId(), "MyBatis 实战进阶", "后端开发", false, 3L, "进阶");
        assertThat(courseDao.update(toUpdate)).isTrue();
        assertThat(courseDao.update(new Course(999999L, "不存在的课程", "测试", false, 1L, "入门"))).isFalse();

        Course updated = courseDao.findById(created.getId());
        assertThat(updated).isNotNull();
        assertThat(updated.getName()).isEqualTo("MyBatis 实战进阶");
        assertThat(updated.isHot()).isFalse();
        assertThat(updated.getTeacherId()).isEqualTo(3L);
        assertThat(updated.getDifficulty()).isEqualTo("进阶");

        Course removed = courseDao.deleteById(created.getId());
        assertThat(removed).isNotNull();
        assertThat(removed.getId()).isEqualTo(created.getId());
        assertThat(courseDao.findById(created.getId())).isNull();
        assertThat(courseDao.deleteById(999999L)).isNull();
    }
}
