package com.yml.lotterysystem.service.dto;

import com.yml.lotterysystem.service.enums.ActivityPrizeStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityUserStatusEnum;
import lombok.Data;

import java.util.List;

/**
 * User: YY_ang
 */
@Data
public class ConvertActivityStatusDTO {
    //活动状态
    private Long activityId;
    //活动目标状态
    private ActivityStatusEnum targetActivityStatus;

    //奖品Id
    private Long prizeId;

    //奖品目标状态
    private ActivityPrizeStatusEnum targetPrizeStatus;

    //人员Id列表
    private List<Long> userIds;

    //
    private ActivityUserStatusEnum targetUserStatus;

}
