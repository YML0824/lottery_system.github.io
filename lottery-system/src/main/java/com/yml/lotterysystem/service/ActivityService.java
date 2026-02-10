package com.yml.lotterysystem.service;

import com.yml.lotterysystem.controller.param.CreateActivityParam;
import com.yml.lotterysystem.controller.param.PageParam;
import com.yml.lotterysystem.service.dto.ActivityDTO;
import com.yml.lotterysystem.service.dto.ActivityDetailDTO;
import com.yml.lotterysystem.service.dto.CreateActivityDTO;
import com.yml.lotterysystem.service.dto.PageListDTO;
import org.springframework.stereotype.Service;

/**
 * User: YY_ang
 */
@Service
public interface ActivityService {
    // 创建活动
    CreateActivityDTO createActivity(CreateActivityParam param);

    // 分页查询活动列表
    PageListDTO<ActivityDTO> findActivityList(PageParam pageParam);

    //获取活动详情
    ActivityDetailDTO getActivityDetail(Long activityId);

    //缓存活动详细信息（读取表数据再缓存）
    void cacheActivity(Long activityId);
}
