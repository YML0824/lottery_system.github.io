package com.yml.lotterysystem.service;

import com.yml.lotterysystem.controller.param.DrawPrizeParam;
import com.yml.lotterysystem.controller.param.ShowWinningRecordsParam;
import com.yml.lotterysystem.dao.dataobject.WinningRecordDO;
import com.yml.lotterysystem.service.dto.WinningRecordDTO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * User: YY_ang
 */
@Service
public interface DrawPrizeService {
    //异步抽奖接口
    void drawPrize(DrawPrizeParam param);

    //校验抽奖请求
    Boolean checkDrawPrize(DrawPrizeParam param);

    //保存中奖者名单
    List<WinningRecordDO> saveWinnerRecords(DrawPrizeParam param);

    //删除活动奖品下的中奖记录
    void deleteRecords(Long activityId,Long prizeId);


    //获取中奖记录
    List<WinningRecordDTO> getRecords(ShowWinningRecordsParam param);
}
