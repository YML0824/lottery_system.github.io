package com.yml.lotterysystem.service.activitystatus.impl;

import com.yml.lotterysystem.controller.param.DrawPrizeParam;
import com.yml.lotterysystem.service.activitystatus.ActivityStatusManager;
import com.yml.lotterysystem.service.dto.ConvertActivityStatusDTO;
import com.yml.lotterysystem.service.enums.ActivityPrizeStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityUserStatusEnum;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User: YY_ang
 */
@SpringBootTest

class ActivityStatusManagerImplTest {
    @Autowired
    private ActivityStatusManager activityStatusManager;

    @Test
    void handlerEvent() {
        ConvertActivityStatusDTO convertActivityStatusDTO = new ConvertActivityStatusDTO();
        convertActivityStatusDTO.setActivityId(24L);
        convertActivityStatusDTO.setTargetActivityStatus(ActivityStatusEnum.COMPLETED);
        convertActivityStatusDTO.setPrizeId(21L);
        convertActivityStatusDTO.setTargetPrizeStatus(ActivityPrizeStatusEnum.COMPLETED);
        List<Long> userIds = Arrays.asList(48L);
        convertActivityStatusDTO.setUserIds(userIds);
        convertActivityStatusDTO.setTargetUserStatus(ActivityUserStatusEnum.COMPLETED);

        activityStatusManager.handlerEvent(convertActivityStatusDTO);
    }
}