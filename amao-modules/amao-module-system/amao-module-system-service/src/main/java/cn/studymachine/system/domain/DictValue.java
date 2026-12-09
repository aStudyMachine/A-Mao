package cn.studymachine.system.domain;

import lombok.Value;

/** 字典键对应的一个可返回的字典值。 */
@Value
public class DictValue {
    Long id;
    String dictKey;
    String value;
}
