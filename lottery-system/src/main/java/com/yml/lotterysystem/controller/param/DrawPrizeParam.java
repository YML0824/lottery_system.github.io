package com.yml.lotterysystem.controller.param;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import java.util.List;

/**
 * User: YY_ang
 */
@Data
public class DrawPrizeParam {
    //活动ID
    @NotNull(message = "活动ID不能为空")
    private Long activityId;

    //奖品ID
    @NotNull(message = "奖品ID不能为空")
    private Long prizeId;

    //奖品等级
    @NotBlank(message = "奖品等级不能为空")
    private String prizeTiers;

    //中奖时间
    @NotNull(message = "中奖时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date winningTime;

    //中奖者列表
    @NotEmpty(message = "中奖者不能为空")  //只能校验List
    @Valid   //这个注解可以校验List里面的元素的值
    private List<Winner>  winnerList;

    //TODO
    @Data
    public static class Winner{
        //中奖者Id
        @NotNull(message = "中奖者Id不能为空")
        private Long userId;
        //中奖者姓名
        @NotNull(message = "中奖者姓名不能为空")
        private String userName;
    }
}
