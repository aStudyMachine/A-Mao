package cn.studymachine.common.redis;

/**
 * Redis 键的定义契约，业务域可用枚举集中维护键模板和过期时间。
 *
 * @author wukun
 * @since 2024 /3/6
 */
public interface IRedisKey {

    /**
     * Redis 键的用途描述。
     *
     * @return 键的描述
     */
    String getName();

    /**
     * Redis 键模板，使用 {@link String#format} 占位符，例如 {@code user:%s}。
     *
     * @return 带占位符的键模板
     */
    String getKeyPattern();

    /**
     * 将调用方参数填入键模板。
     *
     * @param args 按模板顺序传入的参数
     * @return 格式化后的完整 Redis 键
     */
    default String getConcreteKey(Object... args) {
        return String.format(getKeyPattern(), args);
    }

    /**
     * 返回该键约定的过期时间。
     *
     * @return 毫秒数，-1 表示长期保留
     */
    long getExpiredTime();

}
