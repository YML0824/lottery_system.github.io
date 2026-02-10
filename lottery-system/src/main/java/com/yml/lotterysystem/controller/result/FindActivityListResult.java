package com.yml.lotterysystem.controller.result;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * User: YY_ang
 */
@Data
public class FindActivityListResult implements Serializable {
    //总量
    private Integer total;
    //当前列表
    private List<ActivityInfo> records;

    @Data
    public static class ActivityInfo implements Serializable {
        // 活动ID
        private Long activityId;
        // 活动名称
        private String activityName;
        // 活动描述
        private String description;

        //活动是否有效
        private Boolean valid;
    }


}
