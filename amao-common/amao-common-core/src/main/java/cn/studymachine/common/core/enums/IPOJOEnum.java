package cn.studymachine.common.core.enums;

/**
 * POJO 字段所用的枚举原则上实现此接口，提供统一的编码和名称，供序列化、反序列化和接口文档使用。
 * 仅在内部使用的枚举可按需实现。
 *
 * @author wukun
 * @since 2024 /2/1
 */
public interface IPOJOEnum {

    /**
     * 枚举值
     *
     * @return 枚举编码
     */
    Integer getCode();

    /**
     * 枚举名
     *
     * @return 枚举名称
     */
    String getName();


    /**
     * 根据编码查找枚举常量。
     *
     * @param <T> 枚举类型
     * @param enumClazz 枚举类
     * @param code 待匹配的枚举编码
     * @return 对应的枚举常量，编码为 {@code null} 时返回 {@code null}
     * @throws IllegalArgumentException 编码没有对应的枚举常量时
     */
    static <T extends IPOJOEnum> T codeToEnum(Class<T> enumClazz, Integer code) {
        if (code == null) {
            return null;
        }

        for (T element : enumClazz.getEnumConstants()) {
            if (element.getCode().equals(code)) {
                return element;
            }
        }

        throw new IllegalArgumentException(String.format("转换枚举值:[%s] 为 [%s] 枚举异常.", code,
                enumClazz.getName()));
    }
}
