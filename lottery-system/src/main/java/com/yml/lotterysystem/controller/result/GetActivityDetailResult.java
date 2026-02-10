package com.yml.lotterysystem.controller.result;

import com.yml.lotterysystem.service.enums.ActivityPrizeTiersEnum;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * User: YY_ang
 */
@Data
public class GetActivityDetailResult implements Serializable {
    //活动信息

    //活动id
    private Long activityId;
    //活动名称
    private String activityName;
    //活动描述
    private String activityDescription;
    //活动状态
    private Boolean valid;


    //奖品信息（列表）
    private List<Prize> prizeDTOList;


    //人员信息（列表）
    private List<User>  userDTOList;


    @Data
    public static class Prize{
        // 奖品ID
        private Long prizeId;
        // 奖品名称
        private String name;
        // 奖品描述
        private String description;
        // 奖品价格
        private BigDecimal price;

        // 奖品图片URL
        private String imageUrl;


        /**
         * 奖品等级
         * @see ActivityPrizeTiersEnum#getMessage()
         */
        private String tiers;

        //奖品数量
        private Long prizeAmount;

        //奖品状态
        private Boolean valid;

    }

    @Data
    public static class User{
        //用户id
        private Long userId;
        //姓名
        private String UserName;
        //状态
        private Boolean valid;


    }
}
