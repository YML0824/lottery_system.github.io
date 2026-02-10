package com.yml.lotterysystem.controller.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * User: YY_ang
 */
@Data
public class ShowWinningRecordsParam implements Serializable {

    //活动ID
    @NotNull(message = "活动ID不能为空！")
    private Long activityId;

    //奖品ID
    private Long prizeId;


}
