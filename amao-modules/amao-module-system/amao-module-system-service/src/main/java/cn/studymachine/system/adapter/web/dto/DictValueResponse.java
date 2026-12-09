package cn.studymachine.system.adapter.web.dto;

import lombok.Value;

/** 前端字典查询返回的主键、字典键和字典值。 */
@Value
public class DictValueResponse {
    /** 字典值记录主键。 */
    Long id;

    /** 所属字典的键。 */
    String dictKey;

    /** 字典值。 */
    String value;
}
