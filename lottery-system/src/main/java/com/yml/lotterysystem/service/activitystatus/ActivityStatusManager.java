package com.yml.lotterysystem.service.activitystatus;

import com.yml.lotterysystem.service.dto.ConvertActivityStatusDTO;
import org.springframework.stereotype.Service;

/**
 * User: YY_ang
 */
@Service
public interface ActivityStatusManager {
    //处理活动相关状态转换
    void handlerEvent(ConvertActivityStatusDTO convertActivityStatusDTO);


    //回滚处理活动相关状态
    void rollbackHandlerEvent(ConvertActivityStatusDTO convertActivityStatusDTO);
}
