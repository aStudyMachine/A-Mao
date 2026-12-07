package cn.studymachine.common.json.serial;

import cn.studymachine.common.json.config.JacksonConfig;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 通过应用的 Jackson 配置验证安全整数边界和 BigInteger 的完整精度。
 */
class BigNumberSerializerTest {

    private final JsonMapper mapper = createMapper();

    @Test
    void keepsBothSafeIntegerBoundsNumeric() {
        assertEquals("9007199254740991", mapper.writeValueAsString(9007199254740991L));
        assertEquals("-9007199254740991", mapper.writeValueAsString(-9007199254740991L));
        assertEquals("9007199254740991", mapper.writeValueAsString(new BigInteger("9007199254740991")));
        assertEquals("-9007199254740991", mapper.writeValueAsString(new BigInteger("-9007199254740991")));
    }

    @Test
    void serializesUnsafeIntegersWithoutTruncatingBigInteger() {
        assertEquals("\"9007199254740992\"", mapper.writeValueAsString(9007199254740992L));
        assertEquals("\"-9007199254740992\"", mapper.writeValueAsString(-9007199254740992L));
        // 这两个值的低 64 位均为零，只有比较原值才能判为超限。
        assertEquals("\"18446744073709551616\"", mapper.writeValueAsString(new BigInteger("18446744073709551616")));
        assertEquals("\"-18446744073709551616\"", mapper.writeValueAsString(new BigInteger("-18446744073709551616")));
    }

    private static JsonMapper createMapper() {
        JsonMapper.Builder builder = JsonMapper.builder();
        new JacksonConfig().customizer().customize(builder);
        return builder.build();
    }
}
