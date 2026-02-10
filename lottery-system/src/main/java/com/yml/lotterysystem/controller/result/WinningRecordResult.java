package com.yml.lotterysystem.controller.result;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yml.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * User: YY_ang
 */
@Data
public class WinningRecordResult implements Serializable {

    //中奖者Id
    private Long winnerId;

    //中奖者姓名
    private String winnerName;

    //奖品名
    private String prizeName;

    //等级
    private String prizeTier;

    //时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date winningTime;

}
