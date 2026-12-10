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

import com.study.demo.dao.TeacherDao;
import com.study.demo.pojo.Teacher;

/**
 * 讲师假数据访问实现类（Dao 层）：使用读写 teachers.csv 模拟数据库 CURD 操作。
 */
@Primary // 多 Bean 优先级注解：当前阶段优先注入这个 CSV 假数据实现
@Repository // 控制反转（IoC）：使用 Dao 层专用注解，将数据访问实现类交给 Spring 容器创建和管理
public class TeacherDaoMockImpl implements TeacherDao {

    private static final String CSV_HEADER = "id,name,title,specialty";

    private final Path csvPath;

    public TeacherDaoMockImpl(@Value("${teacher.csv-path:src/main/resources/teachers.csv}") String csvFilePath) {
        this.csvPath = Path.of(csvFilePath);
    }

    @Override
    public synchronized List<Teacher> list() {
        if (Files.notExists(csvPath)) {
            return new ArrayList<>();
        }
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            List<Teacher> teachers = new ArrayList<>();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || CSV_HEADER.equals(trimmed)) {
                    continue;
                }
                String[] parts = trimmed.split(",", 4);
                if (parts.length < 4) {
                    continue;
                }
                Long id = Long.parseLong(parts[0].trim());
                String name = parts[1].trim();
                String title = parts[2].trim();
                String specialty = parts[3].trim();
                teachers.add(new Teacher(id, name, title, specialty));
            }
            return teachers;
        } catch (IOException e) {
            throw new RuntimeException("读写讲师 CSV 文件失败: " + csvPath, e);
        }
    }

    @Override
    public synchronized Teacher findById(Long id) {
        if (id == null) {
            return null;
        }
        for (Teacher teacher : list()) {
            if (id.equals(teacher.getId())) {
                return teacher;
            }
        }
        return null;
    }

    @Override
    public synchronized Teacher insert(Teacher teacher) {
        List<Teacher> teachers = list();
        long nextId = teachers.stream()
                .mapToLong(Teacher::getId)
                .max()
                .orElse(0L) + 1;
        Teacher created = new Teacher(nextId, teacher.getName(), teacher.getTitle(), teacher.getSpecialty());
        teacher.setId(nextId);
        teachers.add(created);
        writeAll(teachers);
        return created;
    }

    @Override
    public synchronized boolean update(Teacher teacher) {
        if (teacher == null || teacher.getId() == null) {
            return false;
        }
        List<Teacher> teachers = list();
        for (int i = 0; i < teachers.size(); i++) {
            if (teacher.getId().equals(teachers.get(i).getId())) {
                teachers.set(i, teacher);
                writeAll(teachers);
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized Teacher deleteById(Long id) {
        if (id == null) {
            return null;
        }
        List<Teacher> teachers = list();
        for (int i = 0; i < teachers.size(); i++) {
            if (id.equals(teachers.get(i).getId())) {
                Teacher removed = teachers.remove(i);
                writeAll(teachers);
                return removed;
            }
        }
        return null;
    }

    private void writeAll(List<Teacher> teachers) {
        try {
            if (csvPath.getParent() != null) {
                Files.createDirectories(csvPath.getParent());
            }
            List<String> lines = new ArrayList<>();
            lines.add(CSV_HEADER);
            for (Teacher teacher : teachers) {
                lines.add(teacher.getId()
                        + "," + teacher.getName()
                        + "," + teacher.getTitle()
                        + "," + teacher.getSpecialty());
            }
            Files.write(csvPath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("读写讲师 CSV 文件失败: " + csvPath, e);
        }
    }
}
