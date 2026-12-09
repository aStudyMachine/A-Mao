package cn.studymachine.system.application.model;

import lombok.Value;

/** 字典查询用例返回的单条结果。 */
@Value
public class DictValueResult {
    /** 字典值记录主键。 */
    Long id;

    /** 所属字典的键。 */
    String dictKey;

    /** 字典值。 */
    String value;
}
