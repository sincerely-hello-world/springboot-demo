# Spring Boot 三层架构复盘、全链路解析与 OpenAPI 导出指南

> 本文档对应当前教学项目 `springboot-demo`（Spring Boot `4.2.0` + Java `25`，端口 `60080`），结合 [CoursesController.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/controller/CoursesController.java)、[CourseServiceImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/service/impl/CourseServiceImpl.java)、[CourseDaoMockImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/dao/impl/CourseDaoMockImpl.java) 与 [CourseDaoImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/dao/impl/CourseDaoImpl.java) 的真实代码，梳理三层解耦思想、HTTP 请求全链路及 OpenAPI 导出实践。

---

## 一、项目复盘：我们是如何一步步实现“高内聚、低耦合”的？

### 1. 改造前后对比

- **改造前**：[CoursesController.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/controller/CoursesController.java) 把 **HTTP 请求收发、参数校验、热门课程过滤、内存 `ConcurrentSkipListMap` 数据存储、ID 自增** 全写在同一个类中。一旦把内存存储改成读写 CSV 或 MySQL，就要直接修改控制器代码，耦合度很高。
- **改造后**：课程与讲师模块均按 **Controller → Service → Dao** 三层职责拆开，各司其职；并且把 Dao 层细分为 **假数据 CSV 实现（`CourseDaoMockImpl` / `TeacherDaoMockImpl`）** 与 **真实数据库预留实现（`CourseDaoImpl` / `TeacherDaoImpl`）**，同时在 [courses.csv](file:///D:/game/springboot-demo/src/main/resources/courses.csv) 中新增 `teacherId` 与 `difficulty` 列关联讲师信息。

### 2. 核心设计思想与代码对照

| 设计概念 | 通俗理解 | 本项目中的真实落地 |
| :--- | :--- | :--- |
| **高内聚** | 一个类只做好一件事，不越界干别的层的活 | • **Controller 层**（[CoursesController.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/controller/CoursesController.java) / [TeachersController.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/controller/TeachersController.java)）：只负责接收 HTTP 请求、基础非空/ID 一致性校验、调用 Service、封装 `Result` 返回。<br>• **Service 层**（[CourseServiceImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/service/impl/CourseServiceImpl.java) / [TeacherServiceImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/service/impl/TeacherServiceImpl.java)）：只负责业务处理（如 `listHotCourses()` 过滤 `Course::isHot`、`sanitizeCourse()` 清洗字符串并设置默认难度 `"入门"`、讲师去重批量删除）。<br>• **Dao 层**（[CourseDaoMockImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/dao/impl/CourseDaoMockImpl.java) / [TeacherDaoMockImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/dao/impl/TeacherDaoMockImpl.java)）：只负责读写 [courses.csv](file:///D:/game/springboot-demo/src/main/resources/courses.csv) 与 [teachers.csv](file:///D:/game/springboot-demo/src/main/resources/teachers.csv)，完成自增 ID 计算与按行增删改查。<br>• **POJO 层**（[Course.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/pojo/Course.java)、[Teacher.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/pojo/Teacher.java)、[Result.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/pojo/Result.java)）：纯数据载体，分别表示课程（含 `teacherId`、`difficulty`）、讲师与统一返回外壳。 |
| **低耦合 & 面向接口编程** | 依赖抽象接口，不写死具体实现类，换底层实现不影响上层 | • Controller 里写的是 `private final CourseService courseService;`（接口），而不是 `CourseServiceImpl`。<br>• Service 里写的是 `private final CourseDao courseDao;`（接口），而不是 `CourseDaoMockImpl` 或 `CourseDaoImpl`。 |
| **控制反转（IoC）与分层 Bean 注解** | 不再自己 `new` 对象，把创建与生命周期交给 Spring 容器 | 通用注解 `@Component` 与分层专用注解（`@RestController` / `@Service` / `@Repository`）本质作用一致——都是把类注册为 Spring Bean；换成专用注解后，看类名和注解就能一眼分辨属于哪一层：<br>• Controller 层：`@RestController`（即 `@Controller` + `@ResponseBody`）<br>• Service 层：`@Service`<br>• Dao 层：`@Repository` |
| **依赖注入（DI）与多 Bean 冲突解决** | Spring 自动把需要的接口实现类装配到对象中 | • 当前采用现代 Spring 推荐的 **`final` + 构造器注入**（类中只有一个构造方法时可省略 `@Autowired`）。<br>• 当前容器中有 `CourseDaoMockImpl` 和 `CourseDaoImpl` 两个 `CourseDao` 实现类。我们在 [CourseDaoMockImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/dao/impl/CourseDaoMockImpl.java) 上加了 **`@Primary`**，告诉 Spring 当前优先注入这个假数据 Bean，避免报 `NoUniqueBeanDefinitionException`（要求单个 Bean 但找到两个）。<br>• **备选方式对照**：如果不加 `@Primary`，也可以在 `CourseServiceImpl` 的构造参数上加 `@Qualifier("courseDaoMockImpl")` 按 Bean 名称精确指定。 |

### 3. 依赖注入（DI）的三种方式对比

Spring 支持三种依赖注入写法，当前项目已从方法 1 升级为现代 Spring 最推荐的 **方法 2（`final` + 构造器注入）**：

| 注入方式 | 写法示例（以 `CoursesController` 为例） | 特点与推荐度 |
| :--- | :--- | :--- |
| **方法 1：字段注入**<br>（Field Injection） | `@Autowired`<br>`private CourseService courseService;` | 写法最简短，但**现代 Spring 不推荐**：① 字段不能加 `final`，有被篡改或空指针风险；② 脱离 Spring 容器后无法直接 `new` 传参做纯 Java 单元测试；③ 容易掩盖类依赖过多和循环依赖问题。 |
| **方法 2：`final` + 构造器注入**<br>（Constructor Injection） | `private final CourseService courseService;`<br>`public CoursesController(CourseService courseService) {`<br>&nbsp;&nbsp;&nbsp;&nbsp;`this.courseService = courseService;`<br>`}` | **现代 Spring 官方推荐（当前项目采用）**：① `final` 保证依赖不可变且创建对象时必不为 `null`；② 类中只有 1 个构造器时 `@Autowired` 可省略；③ 单元测试可直接 `new CourseServiceImpl(fakeDao)` 传入假对象，无需启动整个 Spring 容器。 |
| **方法 3：Setter 注入**<br>（Setter Injection） | `private CourseService courseService;`<br>`@Autowired`<br>`public void setCourseService(CourseService courseService) { ... }` | **不太常用（了解即可）**：仅适用于“可选依赖”或运行期极少数需要重新替换依赖的场景，无法保证对象创建完就一定注入成功，也不能用 `final`。 |

---

## 二、启动阶段链路：请求到来之前，Spring 容器做了什么？

当运行 [SpringbootDemoApplication.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/SpringbootDemoApplication.java) 的 `main` 方法时，`@SpringBootApplication` 会触发组件扫描，扫描 `com.study.demo` 及其子包下的所有 Bean 类，按依赖顺序完成装配：

1. **创建 Dao 层 Bean（最底层无业务依赖）**
   - 扫描到 `@Repository` 标注的 `CourseDaoMockImpl`：读取 [application.properties](file:///D:/game/springboot-demo/src/main/resources/application.properties) 中的配置项 `course.csv-path=src/main/resources/courses.csv`，注入构造方法参数 `csvFilePath`，并将该 Bean 标记为 `@Primary`（主选实现）。
   - 扫描到 `@Repository` 标注的 `CourseDaoImpl`：同样注册进 Spring 容器，作为后续接入 SQLite / MySQL 的预留实现。
2. **创建 Service 层 Bean 并通过构造器注入 Dao**
   - 扫描到 `@Service` 标注的 `CourseServiceImpl`，调用唯一构造方法 `CourseServiceImpl(CourseDao courseDao)`。
   - 容器按类型 `CourseDao` 查找，找到 `CourseDaoMockImpl` 和 `CourseDaoImpl` 两个候选 Bean；由于 `CourseDaoMockImpl` 带有 `@Primary`，容器自动把 `CourseDaoMockImpl` 传入构造器并赋值给 `private final CourseDao courseDao`。
3. **创建 Controller 层 Bean 并注册路由**
   - 扫描到 `@RestController` 标注的 `CoursesController`，调用构造方法 `CoursesController(CourseService courseService)`，将 `CourseServiceImpl` 赋值给 `private final CourseService courseService`。
   - Spring MVC 解析类上的 `@RequestMapping("/courses")` 与方法上的 `@GetMapping`、`@GetMapping("/hot")`、`@PostMapping`、`@PutMapping`、`@DeleteMapping`，注册进请求路由表。
4. **启动内嵌 Tomcat**
   - 监听 `server.port=60080`，等待外部 HTTP 请求进入。

---

## 三、完整 HTTP 请求链路讲解（源码级逐站走读）

下面以完整请求流转时序图总览整个调用过程：

```mermaid
sequenceDiagram
    autonumber
    participant Client as 客户端 (浏览器 / Apifox / Postman)
    participant MVC as Spring MVC (DispatcherServlet + Jackson)
    participant Ctrl as CoursesController (@RestController)
    participant Svc as CourseServiceImpl (@Service)
    participant Dao as CourseDaoMockImpl (@Primary @Repository)
    participant CSV as courses.csv (磁盘文件)

    Client->>MVC: 发送 HTTP 请求 (如 POST /courses + JSON)
    MVC->>MVC: 匹配路由并将 JSON 反序列化为 Course 对象
    MVC->>Ctrl: 调用对应方法 (传入参数或 Course 对象)
    Ctrl->>Ctrl: 基础入参校验 (如名称/分类是否为空)
    Ctrl->>Svc: 调用 CourseService 接口方法
    Svc->>Svc: 业务处理 (如 trim() 清洗 / 过滤 hot==true)
    Svc->>Dao: 调用 CourseDao 接口方法
    Dao->>CSV: Files.readAllLines / Files.write (UTF-8)
    CSV-->>Dao: 返回文件文本行 / 完成落盘
    Dao-->>Svc: 返回 Course / List<Course> / boolean
    Svc-->>Ctrl: 返回处理结果
    Ctrl-->>MVC: 包装为 Result.success(...) 或 Result.error(...)
    MVC->>MVC: Jackson 调用 getter 将 Result 序列化为 JSON
    MVC-->>Client: 返回 HTTP 200 + JSON 响应体
```

### 链路走读 1：读操作 + 业务过滤（`GET http://localhost:60080/courses/hot`）

1. **接入与路由匹配**：请求到达 `60080` 端口后，Spring MVC 的 `DispatcherServlet` 匹配到 `CoursesController.getHotCourses()`（`@RequestMapping("/courses")` + `@GetMapping("/hot")`）。
2. **Controller 层**：`getHotCourses()` 不做业务逻辑，直接调用接口方法 `courseService.listHotCourses()`，并把结果用 `Result.success(...)` 包装返回。
3. **Service 层**：`CourseServiceImpl.listHotCourses()` 调用 `courseDao.list()` 获取全量课程，然后用 `.stream().filter(Course::isHot).toList()` **筛选出 `hot == true` 的课程**（体现 Service 层负责业务加工）。
4. **Dao 层与 CSV 读取**：`CourseDaoMockImpl.list()`（`synchronized` 线程安全）检查文件存在后，调用 `Files.readAllLines(csvPath, StandardCharsets.UTF_8)` 按行读取 `src/main/resources/courses.csv`：
   - 跳过空行和表头 `id,name,category,hot`；
   - 对每一行执行 `trimmed.split(",", 4)` 拆成 4 列；
   - 转为 `Long id`、`String name`、`String category`、`boolean hot`，封装为 `Course` 加入 `List<Course>` 返回。
5. **响应序列化**：由于 `CoursesController` 上是 `@RestController`（包含 `@ResponseBody`），Jackson 自动调用 `Result` 的 `getCode()`、`getMsg()`、`getData()`，以及每个 `Course` 的 `getId()`、`getName()`、`getCategory()`、`isHot()`，生成最终 JSON：
   ```json
   {
     "code": 1,
     "msg": "success",
     "data": [
       { "id": 1, "name": "Spring Boot 入门与实战", "category": "后端开发", "hot": true }
     ]
   }
   ```

> 如果是 `GET http://localhost:60080/courses?id=1`，Controller 会通过 `@RequestParam(required = false) Long id` 接收到 `1`，走 `courseService.getById(1L)` -> `courseDao.findById(1L)`；若查不到返回 `null`，Controller 返回 `Result.error("课程不存在，id=1")`（`code=0, data=null`）。

---

### 链路走读 2：写操作 + JSON 反序列化 + CSV 落盘（`POST http://localhost:60080/courses`）

1. **JSON 反序列化（请求进入前）**：客户端传入 JSON 请求体 `{"name": " Redis 缓存实战 ", "category": " 数据库 ", "hot": true}`。`@RequestBody Course request` 触发 Jackson 调用 `Course` 的**无参构造器 `Course()`** 和 **`setName` / `setCategory` / `setHot`**，组装成 Java 对象传入 `CoursesController.createCourse(request)`。
2. **Controller 基础校验**：判断 `request == null || isBlank(request.getName()) || isBlank(request.getCategory())`。若名称或分类为空白，直接拦截并返回 `Result.error("课程名称和分类不能为空")`，不会进入 Service 和 Dao。
3. **Service 数据清洗**：`CourseServiceImpl.createCourse(request)` 调用 `sanitizeCourse(null, course)` 对 `name` 和 `category` 执行 `.trim()` 去除前后多余空格，再调用 `courseDao.insert(toCreate)`。
4. **Dao 计算自增主键并写回 CSV**：`CourseDaoMockImpl.insert(...)` 先调用 `list()` 读出已有全部课程，通过 `courses.stream().mapToLong(Course::getId).max().orElse(0L) + 1` 计算新 ID（如已有最大 ID 为 5，则新 ID 为 6），将新 `Course` 追加到列表后调用私有方法 `writeAll(courses)`：
   - 拼接表头 `"id,name,category,hot"` 和所有课程行；
   - 使用 `Files.write(csvPath, lines, StandardCharsets.UTF_8)` 写回 `src/main/resources/courses.csv`。
5. **返回结果**：`created`（已带上生成的 `id=6`）沿 `Dao -> Service -> Controller` 原路返回，最终输出 `Result.success(created)` JSON。

---

### 链路走读 3：修改、删除与不存在提示链路（`PUT` / `DELETE`）

- **整体修改（`PUT /courses`）**：
  - Controller 支持两种传 ID 方式：`?id=1` 查询参数或 JSON 请求体中的 `id` 字段。若两者都传且不相等，返回 `Result.error("请求参数中的课程 ID 与请求体中的 ID 不一致")`；若都为空或名称/分类为空，返回 `Result.error("课程 ID、名称和分类不能为空")`。
  - 校验通过后，Service 清洗字符串并调用 `courseDao.update(cleaned)`；Dao 遍历找到对应 `id` 的行替换并 `writeAll()` 写回 CSV。如果目标 ID 不存在，Dao 返回 `false` -> Service 返回 `null` -> Controller 返回 `Result.error("课程不存在，id=" + targetId)`。
- **按 ID 删除（`DELETE /courses?id=1`）**：
  - `@RequestParam Long id` 默认必填，若请求没传 `id` 参数，Spring MVC 直接返回 HTTP `400 Bad Request`。
  - 传入后进入 `courseService.deleteCourse(id)` -> `courseDao.deleteById(id)`：找到则从列表移除并 `writeAll()` 写回 CSV，返回被删除的 `Course`；找不到则返回 `null`，Controller 返回 `Result.error("课程不存在，id=" + id)`。

---

## 四、低耦合实战推演：未来接入 SQLite / MySQL 时需要改哪里？

得益于面向接口编程与 Spring IoC/DI，未来从 CSV 切换到真实数据库时：

1. **Controller 层（[CoursesController.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/controller/CoursesController.java)）**：**0 改动**。
2. **Service 层（[CourseServiceImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/service/impl/CourseServiceImpl.java)）**：**0 改动**（依然注入 `CourseDao` 接口）。
3. **Dao 层**：
   - 在 [CourseDaoImpl.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/dao/impl/CourseDaoImpl.java) 中实现真实的 JDBC / MyBatis / JPA 数据库 CRUD 代码；
   - 把 **`@Primary` 注解从 `CourseDaoMockImpl` 移动到 `CourseDaoImpl`**（或删掉 `CourseDaoMockImpl` 的 `@Primary` 并在需要时用 `@Qualifier("courseDaoImpl")` 指定），整个项目就会自动切换到真实数据库。

---

## 五、如何导出 OpenAPI 接口手册并导入 Apifox / Postman？

### 方案对比：三种常见做法

1. **方式一：直接编写/使用标准 OpenAPI 3.1 YAML 文件导入（当前教学阶段最推荐）**
   - **优点**：**零第三方依赖、不修改现有教学代码**，且 100% 兼容当前的 Spring Boot `4.2.0` 环境；同时可以手写清晰的中文接口描述和精确的 JSON 请求/响应示例。
   - **Apifox 导入步骤**：打开项目 -> 左侧边栏选择 **「项目设置」→「导入数据」**（或点击接口面板的 **「导入」**）-> 选择 **`OpenAPI (Swagger)`** -> 直接导入项目根目录现成的 [courses-openapi.yaml](file:///D:/game/springboot-demo/courses-openapi.yaml)（或将下方附录保存/粘贴为 YAML）-> 确认导入即可直接点击「发送」调试全部接口。
   - **Postman 导入步骤**：点击左上角 **`Import`** -> 选择 **`Files`** 或 **`Raw text`** -> 选中项目根目录下的 [courses-openapi.yaml](file:///D:/game/springboot-demo/courses-openapi.yaml)（或直接粘贴下方 YAML）-> 选择导入为 `Postman Collection` -> 导入后即可在左侧 Collection 中直接测试。

2. **方式二：接入 `springdoc-openapi` 自动生成接口文档（工程化常用）**
   - **原理**：在 `pom.xml` 中加入 `springdoc-openapi-starter-webmvc-ui` 依赖，启动项目后 Spring Boot 会自动扫描 `@RestController`、`@GetMapping`、`@RequestBody` 等注解，并暴露两个标准地址：
     - JSON 格式 OpenAPI 描述：`http://localhost:60080/v3/api-docs`
     - YAML 格式 OpenAPI 描述：`http://localhost:60080/v3/api-docs.yaml`
     - 在线 Swagger UI 调试页：`http://localhost:60080/swagger-ui.html`
   - **在 Apifox / Postman 中导入**：直接将 `http://localhost:60080/v3/api-docs` 地址填入导入面板的「URL 导入」（Apifox 还支持定时同步 URL）。
   - **在本项目中使用时的 2 个重要注意事项**：
     1. **版本兼容性**：本项目使用的是 **Spring Boot `4.2.0`**（对应 Spring Framework 7 与 Jackson 3），如果引入依赖，必须选用适配 Spring Boot 4 的 **`springdoc-openapi-starter-webmvc-ui` `3.x`** 版本（旧版 `2.x` 仅支持 Spring Boot 3，直接引入会启动报错）。
     2. **通用 `Result` 的返回值结构识别**：当前 [Result.java](file:///D:/game/springboot-demo/src/main/java/com/study/demo/pojo/Result.java) 中的 `data` 字段类型是 `Object`，如果不把 `Result` 改为泛型 `Result<T>` 或补充 `@Operation` / `@Schema` 注解，自动生成出来的文档里 `data` 只会显示为一个无字段详情的泛用 `object`；而手写 OpenAPI 文件（方式一）则可以精确写出每条接口的请求/响应示例。

3. **方式三：IDE 插件扫描（如 Apifox Helper）**
   - 传统 IntelliJ IDEA 中可安装 **Apifox Helper** 插件，右键 Controller 一键同步到 Apifox（不依赖项目加任何 Maven 包）。当前使用的是 OpenIDEA，建议直接使用项目根目录现成的 OpenAPI 3.1 YAML 文件 [courses-openapi.yaml](file:///D:/game/springboot-demo/courses-openapi.yaml)（方式一）或后续接入 `springdoc-openapi` 3.x（方式二）。

---

### 附录：可直接导入 Apifox / Postman 的完整 OpenAPI 3.1.0 手册

项目根目录已同步导出 [courses-openapi.yaml](file:///D:/game/springboot-demo/courses-openapi.yaml)（UTF-8 编码），可直接导入 Apifox / Postman，也可复制下方完整 YAML 使用（测试前请先启动 `SpringbootDemoApplication`，确保服务运行在 `60080` 端口）：

> **OpenAPI 3.1 响应校验说明**：本手册采用 OpenAPI `3.1.0` 类型数组语法，按接口实际返回细分响应 Schema——单对象接口的 `data` 使用 `type: [object, "null"]` 并声明完整业务 `properties`，列表接口使用 `type: [array, "null"]`，同时支持单查与列表的接口使用 `type: [object, array, "null"]`。这样可以避免旧版无类型 `nullable: true` 在接口正常返回数据时被误判为“非 `null` 导致测试失败”。

```yaml
openapi: 3.1.0
info:
  title: Spring Boot 课程与讲师管理 CURD 教学接口
  description: 基于 Controller -> Service -> Dao 三层架构实现的课程与讲师增删改查接口（OpenAPI 3.1 规范）。
  version: 1.2.0
servers:
  - url: http://localhost:60080
    description: 本地开发环境 (server.port=60080)

tags:
  - name: 课程管理
    description: /courses 课程增删改查与热门课程查询接口
  - name: 讲师管理
    description: /teachers 讲师增删改查接口

paths:
  /courses:
    get:
      tags:
        - 课程管理
      summary: 查询全部课程或按 ID 查询单门课程
      description: 不传 id 参数时返回全部课程列表（array）；传入 id 时返回指定课程对象（object），不存在返回 code=0 且 data=null。
      parameters:
        - name: id
          in: query
          required: false
          description: 可选课程 ID（不传则查询全部课程）
          schema:
            type: integer
            format: int64
          example: 1
      responses:
        '200':
          description: 统一响应 Result（code=1 成功，code=0 失败）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CourseOrListResult'
              examples:
                listSuccess:
                  summary: 查询全部课程成功
                  value:
                    code: 1
                    msg: success
                    data:
                      - id: 1
                        name: Spring Boot 入门与实战
                        category: 后端开发
                        hot: true
                        teacherId: 1
                        difficulty: 入门
                      - id: 2
                        name: Java 核心技术进阶
                        category: 编程语言
                        hot: true
                        teacherId: 2
                        difficulty: 进阶
                getByIdSuccess:
                  summary: 按 ID 查询单门课程成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 1
                      name: Spring Boot 入门与实战
                      category: 后端开发
                      hot: true
                      teacherId: 1
                      difficulty: 入门
                notFound:
                  summary: 按 ID 查询不存在
                  value:
                    code: 0
                    msg: 课程不存在，id=999
                    data: null

    post:
      tags:
        - 课程管理
      summary: 新增课程
      description: 新增课程并自动生成自增 ID；teacherId 与 difficulty 为可选字段（difficulty 默认为 "入门"）。
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateCourseInput'
            example:
              name: Redis 缓存实战
              category: 数据库
              hot: true
              teacherId: 3
              difficulty: 进阶
      responses:
        '200':
          description: 统一响应 Result（成功时 data 为新建的课程对象，失败时为 null）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CourseResult'
              examples:
                createSuccess:
                  summary: 新增成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 6
                      name: Redis 缓存实战
                      category: 数据库
                      hot: true
                      teacherId: 3
                      difficulty: 进阶
                invalidParam:
                  summary: 名称或分类为空
                  value:
                    code: 0
                    msg: 课程名称和分类不能为空
                    data: null

    put:
      tags:
        - 课程管理
      summary: 整体替换修改课程
      description: 可通过查询参数 id 或请求体中的 id 指定目标课程；若两者同时传入则必须一致。
      parameters:
        - name: id
          in: query
          required: false
          description: 可选课程 ID（也可直接放在请求体 JSON 中）
          schema:
            type: integer
            format: int64
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/Course'
            example:
              id: 1
              name: Spring Boot 深度实践
              category: 后端架构
              hot: false
              teacherId: 2
              difficulty: 高级
      responses:
        '200':
          description: 统一响应 Result（成功时 data 为修改后的课程对象，失败时为 null）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CourseResult'
              examples:
                updateSuccess:
                  summary: 修改成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 1
                      name: Spring Boot 深度实践
                      category: 后端架构
                      hot: false
                      teacherId: 2
                      difficulty: 高级
                notFound:
                  summary: 目标课程不存在
                  value:
                    code: 0
                    msg: 课程不存在，id=999
                    data: null

    delete:
      tags:
        - 课程管理
      summary: 根据 ID 删除课程
      description: 移除指定 ID 的课程记录并返回被删除的课程对象。
      parameters:
        - name: id
          in: query
          required: true
          description: 要删除的课程 ID
          schema:
            type: integer
            format: int64
          example: 1
      responses:
        '200':
          description: 统一响应 Result（成功时 data 为被删除的课程对象，失败时为 null）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CourseResult'
              examples:
                deleteSuccess:
                  summary: 删除成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 1
                      name: Spring Boot 入门与实战
                      category: 后端开发
                      hot: true
                      teacherId: 1
                      difficulty: 入门
                notFound:
                  summary: 目标课程不存在
                  value:
                    code: 0
                    msg: 课程不存在，id=999
                    data: null
        '400':
          description: 缺少必填查询参数 id

  /courses/hot:
    get:
      tags:
        - 课程管理
      summary: 查询热门课程列表
      description: 在 Service 层筛选出 hot 为 true 的课程列表。
      responses:
        '200':
          description: 统一响应 Result（data 为热门课程数组）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/CourseListResult'
              example:
                code: 1
                msg: success
                data:
                  - id: 1
                    name: Spring Boot 入门与实战
                    category: 后端开发
                    hot: true
                    teacherId: 1
                    difficulty: 入门
                  - id: 4
                    name: Docker 与云原生部署
                    category: 运维部署
                    hot: true
                    teacherId: 4
                    difficulty: 高级

  /teachers:
    get:
      tags:
        - 讲师管理
      summary: 查询全部讲师或按 ID 查询单名讲师
      description: 不传 id 参数时返回全部讲师列表（array）；传入 id 时返回指定讲师对象（object），不存在返回 code=0 且 data=null。
      parameters:
        - name: id
          in: query
          required: false
          description: 可选讲师 ID（不传则查询全部讲师）
          schema:
            type: integer
            format: int64
          example: 1
      responses:
        '200':
          description: 统一响应 Result
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/TeacherOrListResult'
              examples:
                listSuccess:
                  summary: 查询全部讲师成功
                  value:
                    code: 1
                    msg: success
                    data:
                      - id: 1
                        name: 张明
                        title: 首席架构师
                        specialty: 后端开发
                      - id: 2
                        name: 李华
                        title: 高级讲师
                        specialty: 编程语言
                getByIdSuccess:
                  summary: 按 ID 查询单名讲师成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 1
                      name: 张明
                      title: 首席架构师
                      specialty: 后端开发
                notFound:
                  summary: 按 ID 查询不存在
                  value:
                    code: 0
                    msg: 讲师不存在，id=999
                    data: null

    post:
      tags:
        - 讲师管理
      summary: 新增讲师
      description: 新增讲师并由 Dao 层自动生成 ID。
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateTeacherInput'
            example:
              name: 陈晨
              title: 算法讲师
              specialty: 计算机基础
      responses:
        '200':
          description: 统一响应 Result（成功时 data 为新建的讲师对象，失败时为 null）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/TeacherResult'
              examples:
                createSuccess:
                  summary: 新增成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 5
                      name: 陈晨
                      title: 算法讲师
                      specialty: 计算机基础
                invalidParam:
                  summary: 必填字段为空
                  value:
                    code: 0
                    msg: 讲师姓名、职称和擅长领域不能为空
                    data: null

    put:
      tags:
        - 讲师管理
      summary: 整体替换修改讲师信息
      description: 请求体中必须包含讲师 id、name、title 和 specialty。
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/Teacher'
            example:
              id: 1
              name: 张明
              title: 资深架构总监
              specialty: 微服务架构
      responses:
        '200':
          description: 统一响应 Result（成功时 data 为修改后的讲师对象，失败时为 null）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/TeacherResult'
              examples:
                updateSuccess:
                  summary: 修改成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 1
                      name: 张明
                      title: 资深架构总监
                      specialty: 微服务架构
                notFound:
                  summary: 目标讲师不存在
                  value:
                    code: 0
                    msg: 讲师不存在，id=999
                    data: null

    delete:
      tags:
        - 讲师管理
      summary: 按 ID 删除或按 IDs 批量删除讲师
      description: 支持传入单条 ?id=1（返回单对象）或批量 ?ids=1,3（返回对象数组），id 与 ids 不能同时传入。
      parameters:
        - name: id
          in: query
          required: false
          description: 单个讲师 ID
          schema:
            type: integer
            format: int64
        - name: ids
          in: query
          required: false
          description: 批量删除的讲师 ID 列表
          schema:
            type: array
            items:
              type: integer
              format: int64
      responses:
        '200':
          description: 统一响应 Result（单删返回讲师对象，批删返回讲师数组，失败返回 null）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/TeacherOrListResult'
              examples:
                deleteSingleSuccess:
                  summary: 单条删除成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 1
                      name: 张明
                      title: 首席架构师
                      specialty: 后端开发
                deleteBatchSuccess:
                  summary: 批量删除成功
                  value:
                    code: 1
                    msg: success
                    data:
                      - id: 1
                        name: 张明
                        title: 首席架构师
                        specialty: 后端开发
                      - id: 3
                        name: 王芳
                        title: 数据库专家
                        specialty: 数据库
                notFound:
                  summary: 目标讲师不存在
                  value:
                    code: 0
                    msg: 讲师不存在，id=999
                    data: null

  /teachers/{id}:
    delete:
      tags:
        - 讲师管理
      summary: 按路径参数 ID 删除单名讲师
      parameters:
        - name: id
          in: path
          required: true
          description: 讲师 ID
          schema:
            type: integer
            format: int64
          example: 1
      responses:
        '200':
          description: 统一响应 Result（成功时 data 为被删除的讲师对象，失败时为 null）
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/TeacherResult'
              examples:
                deleteSuccess:
                  summary: 删除成功
                  value:
                    code: 1
                    msg: success
                    data:
                      id: 1
                      name: 张明
                      title: 首席架构师
                      specialty: 后端开发
                notFound:
                  summary: 目标讲师不存在
                  value:
                    code: 0
                    msg: 讲师不存在，id=999
                    data: null

components:
  schemas:
    Course:
      type: object
      required:
        - id
        - name
        - category
        - hot
      properties:
        id:
          type: integer
          format: int64
          description: 课程 ID
          example: 1
        name:
          type: string
          description: 课程名称
          example: Spring Boot 入门与实战
        category:
          type: string
          description: 课程分类
          example: 后端开发
        hot:
          type: boolean
          description: 是否为热门课程
          example: true
        teacherId:
          type: [integer, "null"]
          format: int64
          description: 讲师 ID（关联讲师表中的 id，可选）
          example: 1
        difficulty:
          type: [string, "null"]
          description: 课程难度（如 入门、进阶、高级，可选，默认 入门）
          example: 入门

    CreateCourseInput:
      type: object
      required:
        - name
        - category
      properties:
        name:
          type: string
          description: 课程名称（必填，非空白）
          example: Redis 缓存实战
        category:
          type: string
          description: 课程分类（必填，非空白）
          example: 数据库
        hot:
          type: boolean
          description: 是否为热门课程（默认 false）
          example: true
        teacherId:
          type: [integer, "null"]
          format: int64
          description: 讲师 ID（可选）
          example: 3
        difficulty:
          type: [string, "null"]
          description: 课程难度（可选，未传默认 入门）
          example: 进阶

    Teacher:
      type: object
      required:
        - id
        - name
        - title
        - specialty
      properties:
        id:
          type: integer
          format: int64
          description: 讲师 ID
          example: 1
        name:
          type: string
          description: 讲师姓名
          example: 张明
        title:
          type: string
          description: 职称
          example: 首席架构师
        specialty:
          type: string
          description: 专长领域
          example: 后端开发

    CreateTeacherInput:
      type: object
      required:
        - name
        - title
        - specialty
      properties:
        name:
          type: string
          description: 讲师姓名（必填，非空白）
          example: 陈晨
        title:
          type: string
          description: 职称（必填，非空白）
          example: 算法讲师
        specialty:
          type: string
          description: 专长领域（必填，非空白）
          example: 计算机基础

    CourseResult:
      type: object
      required:
        - code
        - msg
        - data
      properties:
        code:
          type: integer
          description: 响应状态码（1 成功，0 失败）
          example: 1
        msg:
          type: string
          description: 提示信息
          example: success
        data:
          type: [object, "null"]  # 关键：类型可以是 object 或 null
          description: 课程数据（成功时为课程对象，失败时为 null）
          properties:
            id:
              type: integer
              format: int64
              description: 课程 ID
            name:
              type: string
              description: 课程名称
            category:
              type: string
              description: 课程分类
            hot:
              type: boolean
              description: 是否为热门课程
            teacherId:
              type: [integer, "null"]
              format: int64
              description: 讲师 ID（可选）
            difficulty:
              type: [string, "null"]
              description: 课程难度（可选）

    CourseListResult:
      type: object
      required:
        - code
        - msg
        - data
      properties:
        code:
          type: integer
          description: 响应状态码（1 成功，0 失败）
          example: 1
        msg:
          type: string
          description: 提示信息
          example: success
        data:
          type: [array, "null"]  # 列表接口：类型可以是 array 或 null
          description: 课程列表数据（成功时为课程数组，失败时为 null）
          items:
            $ref: '#/components/schemas/Course'

    CourseOrListResult:
      type: object
      required:
        - code
        - msg
        - data
      properties:
        code:
          type: integer
          description: 响应状态码（1 成功，0 失败）
          example: 1
        msg:
          type: string
          description: 提示信息
          example: success
        data:
          type: [object, array, "null"]  # 全查为 array，按 ID 单查为 object，不存在为 null
          description: 响应数据（查询全部为课程数组，按 ID 查询为单门课程对象，未找到为 null）
          properties:
            id:
              type: integer
              format: int64
              description: 课程 ID
            name:
              type: string
              description: 课程名称
            category:
              type: string
              description: 课程分类
            hot:
              type: boolean
              description: 是否为热门课程
            teacherId:
              type: [integer, "null"]
              format: int64
              description: 讲师 ID（可选）
            difficulty:
              type: [string, "null"]
              description: 课程难度（可选）
          items:
            $ref: '#/components/schemas/Course'

    TeacherResult:
      type: object
      required:
        - code
        - msg
        - data
      properties:
        code:
          type: integer
          description: 响应状态码（1 成功，0 失败）
          example: 1
        msg:
          type: string
          description: 提示信息
          example: success
        data:
          type: [object, "null"]  # 关键：类型可以是 object 或 null
          description: 讲师数据（成功时为讲师对象，失败时为 null）
          properties:
            id:
              type: integer
              format: int64
              description: 讲师 ID
            name:
              type: string
              description: 讲师姓名
            title:
              type: string
              description: 职称
            specialty:
              type: string
              description: 专长领域

    TeacherOrListResult:
      type: object
      required:
        - code
        - msg
        - data
      properties:
        code:
          type: integer
          description: 响应状态码（1 成功，0 失败）
          example: 1
        msg:
          type: string
          description: 提示信息
          example: success
        data:
          type: [object, array, "null"]  # 单条为 object，列表/批删为 array，失败为 null
          description: 响应数据（单条操作为讲师对象，列表/批量操作为讲师数组，失败时为 null）
          properties:
            id:
              type: integer
              format: int64
              description: 讲师 ID
            name:
              type: string
              description: 讲师姓名
            title:
              type: string
              description: 职称
            specialty:
              type: string
              description: 专长领域
          items:
            $ref: '#/components/schemas/Teacher'
```
