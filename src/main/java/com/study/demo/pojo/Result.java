package com.study.demo.pojo;

/**
 * 统一接口响应结果包装类。
 */
public class Result {

    private Integer code;
    private String msg;
    private Object data;

    /**
     * 无参构造方法，供 Jackson 解析使用。
     */
    public Result() {
    }

    /**
     * 全参构造方法。
     *
     * @param code 响应状态码（1 表示成功，0 表示失败）
     * @param msg  提示信息
     * @param data 响应数据
     */
    public Result(Integer code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 构造无数据的成功响应（适用于新增、删除等无需返回数据的场景）。
     *
     * @return 成功响应对象
     */
    public static Result success() {
        return new Result(1, "success", null);
    }

    /**
     * 构造携带数据的成功响应（适用于查询或需要返回实体数据的场景）。
     *
     * @param data 响应数据
     * @return 成功响应对象
     */
    public static Result success(Object data) {
        return new Result(1, "success", data);
    }

    /**
     * 构造失败响应。
     *
     * @param msg 错误提示信息
     * @return 失败响应对象
     */
    public static Result error(String msg) {
        return new Result(0, msg, null);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }


    //不重写 `toString()` 时，默认打印的是**对象标识**；
    // 重写之后，可以打印出里面 `code、msg、data` 的内容，
    // 方便调试、日志查看。
    @Override
    public String toString() {
        return "Result{"
                + "code=" + code
                + ", msg='" + msg + '\''
                + ", data=" + data
                + '}';
    }
}


//
//### Jackson 依靠 getter 的核心规则
//
//    Jackson 序列化（Java 对象 → JSON）：找 `getXxx()`；
//        反序列化（JSON → Java 对象）：找 `setXxx()`，或者构造器。
//        它遵循 JavaBean 命名规范：
//
//- 字段 `private String name`
//    - getter：`public String getName()`
//    - setter：`public void setName(String name)`
//    - boolean 类型特殊：`private boolean enabled`，getter 可以是 `isEnabled()`（优先识别），setter 还是 `setEnabled(boolean)`。
//
//    >
//    > 方法名去掉 `get/is`，首字母小写，就是 JSON 的 key。`getName()` → `{"name":"..."}`。
//
//    #### 常见踩坑
//
//    1. **权限必须 public**
//        getter /setter 不是 public，Jackson 默认找不到，字段不会出现在 JSON 里。
//        private 的 getter 不行。
//    2. **名字要严格匹配规范，不要乱缩写**
//        `getID()` 会映射成 `iD`；想要 `id`，写 `getId()`。
//    3. **不要同时写冲突的 getter**
//         同一个字段多个 getter，容易出现重复 key、序列化异常。
//    4. **如果用 record：不需要手写 getter/setter**
//        record 自动生成 `name()` 这种访问方法，Jackson 新版原生支持。
//    5. **getter 不是只能用来输出给前端**
//        框架、工具（日志、反射工具）很多也依赖 getter。
