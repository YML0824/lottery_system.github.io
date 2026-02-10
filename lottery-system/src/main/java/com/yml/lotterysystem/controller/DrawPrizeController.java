package com.yml.lotterysystem.controller;

import com.yml.lotterysystem.common.pojo.CommonResult;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import com.yml.lotterysystem.controller.param.DrawPrizeParam;
import com.yml.lotterysystem.controller.param.ShowWinningRecordsParam;
import com.yml.lotterysystem.controller.result.WinningRecordResult;
import com.yml.lotterysystem.service.DrawPrizeService;
import com.yml.lotterysystem.service.dto.WinningRecordDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * User: YY_ang
 */

@RestController
public class DrawPrizeController {
    private static final Logger log = LoggerFactory.getLogger(DrawPrizeController.class);

    @Autowired
    private DrawPrizeService drawPrizeService;

    @PostMapping("/draw-prize")
    public CommonResult<Boolean>  drawPrize(
            @Validated @RequestBody DrawPrizeParam param) {
        log.info("drawPrize DrawPrizeParam:{}", param);
        //service
        drawPrizeService.drawPrize(param);
        return CommonResult.success(true);
    }

    @RequestMapping("/winning-records/show")
    public CommonResult<List<WinningRecordResult>> showWinningRecords(
            @Validated @RequestBody ShowWinningRecordsParam param){
        log.info("showWinningRecords ShowWinningRecordsParam:{}",
                JacksonUtil.writeValueAsString(param));
        List<WinningRecordDTO> winningRecordDTOList =  drawPrizeService.getRecords(param);

        return CommonResult.success(converToWinningRecordsResultList(winningRecordDTOList));
    }

    private List<WinningRecordResult> converToWinningRecordsResultList(
            List<WinningRecordDTO> winningRecordDTOList) {
        if (CollectionUtils.isEmpty(winningRecordDTOList)) {
            return Arrays.asList();
        }
        return winningRecordDTOList.stream()
                .map(WinningRecordDTO ->{
                    WinningRecordResult  winningRecordResult = new WinningRecordResult();
                    winningRecordResult.setWinnerId(WinningRecordDTO.getWinnerId());
                    winningRecordResult.setWinnerName(WinningRecordDTO.getWinnerName());
                    winningRecordResult.setPrizeName(WinningRecordDTO.getPrizeName());
                    winningRecordResult.setPrizeTier(WinningRecordDTO.getPrizeTier());
                    winningRecordResult.setWinningTime(WinningRecordDTO.getWinningTime());
                    return winningRecordResult;
                }).collect(Collectors.toList());
    }
}













