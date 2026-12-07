package cn.studymachine.common.json.serial;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.annotation.JacksonStdImpl;
import tools.jackson.databind.ser.jdk.NumberSerializer;

import java.math.BigInteger;

/**
 * 为 Long 和 BigInteger 保留 JavaScript 可精确表示的整数。
 * 安全范围内写 JSON 数字，超出范围时写十进制字符串。
 *
 * @author Lion Li
 */
@JacksonStdImpl
public class BigNumberSerializer extends NumberSerializer {

    /**
     * 根据 JS Number.MAX_SAFE_INTEGER 与 Number.MIN_SAFE_INTEGER 得来
     */
    private static final long MAX_SAFE_INTEGER = 9007199254740991L;
    private static final long MIN_SAFE_INTEGER = -9007199254740991L;
    private static final BigInteger BIG_MAX_SAFE_INTEGER = BigInteger.valueOf(MAX_SAFE_INTEGER);
    private static final BigInteger BIG_MIN_SAFE_INTEGER = BigInteger.valueOf(MIN_SAFE_INTEGER);

    /**
     * 提供实例
     */
    public static final BigNumberSerializer INSTANCE = new BigNumberSerializer(Number.class);

    public BigNumberSerializer(Class<? extends Number> rawType) {
        super(rawType);
    }

    @Override
    public void serialize(Number value, JsonGenerator gen, SerializationContext provider) {
        if (isSafeInteger(value)) {
            super.serialize(value, gen, provider);
        } else {
            gen.writeString(value.toString());
        }
    }

    private static boolean isSafeInteger(Number value) {
        // BigInteger 转 long 会截断高位，必须直接比较原值。两个端点都可精确表示。
        if (value instanceof BigInteger integer) {
            return integer.compareTo(BIG_MIN_SAFE_INTEGER) >= 0 && integer.compareTo(BIG_MAX_SAFE_INTEGER) <= 0;
        }
        long integer = value.longValue();
        return integer >= MIN_SAFE_INTEGER && integer <= MAX_SAFE_INTEGER;
    }
}
