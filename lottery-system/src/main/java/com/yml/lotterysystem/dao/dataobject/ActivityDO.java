package com.yml.lotterysystem.dao.dataobject;

import com.yml.lotterysystem.service.enums.ActivityStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * User: YY_ang
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ActivityDO extends BaseDO {
    // 活动名称
    private String activityName;
    // 活动描述
    private String description;
    // 活动状态
    private String status;
}
