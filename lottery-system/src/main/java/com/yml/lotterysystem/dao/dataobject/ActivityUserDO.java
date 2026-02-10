package com.yml.lotterysystem.dao.dataobject;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * User: YY_ang
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ActivityUserDO extends BaseDO{
    //关联的活动ID
    private Long activityId;
    //关联的人员ID
    private Long userId;
    //关联的人员名字
    private String UserName;
    //关联的人员状态
    private String status;

}
