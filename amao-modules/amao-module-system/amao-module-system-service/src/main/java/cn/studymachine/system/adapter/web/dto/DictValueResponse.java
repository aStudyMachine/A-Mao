package cn.studymachine.system.adapter.web.dto;

import lombok.Value;

/** 前端字典查询返回的主键、字典键和字典值。 */
@Value
public class DictValueResponse {
    Long id;
    String dictKey;
    String value;
}
