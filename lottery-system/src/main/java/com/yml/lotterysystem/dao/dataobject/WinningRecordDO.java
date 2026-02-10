package com.yml.lotterysystem.dao.dataobject;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * User: YY_ang
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class WinningRecordDO extends BaseDO {

    //活动ID
    private Long activityId;

    //活动名称
    private String activityName;

    //奖品ID
    private Long prizeId;

    //奖品名称
    private String prizeName;

    //奖品等级
    private String prizeTier;

    //中奖者ID
    private Long winnerId;

    //中奖者名称
    private String winnerName;


    //中奖者邮箱
    private String winnerEmail;

    //中奖者手机号
    private Encrypt winnerPhoneNumber;

    //中奖时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date winningTime;
}
