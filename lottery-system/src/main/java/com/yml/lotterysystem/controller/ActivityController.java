package com.yml.lotterysystem.controller;

import com.yml.lotterysystem.common.errorcode.ControllerErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ControllerException;
import com.yml.lotterysystem.common.pojo.CommonResult;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import com.yml.lotterysystem.controller.param.CreateActivityParam;
import com.yml.lotterysystem.controller.param.PageParam;
import com.yml.lotterysystem.controller.result.CreateActivityResult;
import com.yml.lotterysystem.controller.result.FindActivityListResult;
import com.yml.lotterysystem.controller.result.GetActivityDetailResult;
import com.yml.lotterysystem.service.ActivityService;
import com.yml.lotterysystem.service.dto.ActivityDTO;
import com.yml.lotterysystem.service.dto.ActivityDetailDTO;
import com.yml.lotterysystem.service.dto.CreateActivityDTO;
import com.yml.lotterysystem.service.dto.PageListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * User: YY_ang
 */
@Slf4j
@RestController
@RequestMapping("/activity")
public class ActivityController {
//    private static final Logger log = LoggerFactory.getLogger(ActivityController.class);

    @Autowired
    private ActivityService activityService;

    /**
     * 创建活动
     */
    @PostMapping("/create")
    public CommonResult<CreateActivityResult> createActivity(
            @Validated @RequestBody CreateActivityParam param) {
        log.info("createActivity CreateActivityParam: {}",
                JacksonUtil.writeValueAsString(param));
         return CommonResult.success(
                 convertToCreateActivityResult(activityService.createActivity(param)));

    }

    private CreateActivityResult convertToCreateActivityResult(CreateActivityDTO createActivityDTO) {
        log.info("convertToCreateActivityResult CreateActivityDTO: {}",
                JacksonUtil.writeValueAsString(createActivityDTO));
        if (createActivityDTO == null){
            throw new ControllerException(ControllerErrorCodeConstants.CREATE_ACTIVITY_ERROR);
        }
        CreateActivityResult result = new CreateActivityResult();
        result.setActivityId(createActivityDTO.getActivityId());
        return result;
    }

    /**
     * 获取活动列表
     */
    @GetMapping("/find-list")
    public CommonResult<FindActivityListResult> findActivityList(
             PageParam pageParam) {
        log.info("findActivityList PageParam: {}", JacksonUtil.writeValueAsString(pageParam));
        return CommonResult.success(
                convertToFindActivityListResult(
                        activityService.findActivityList(pageParam)));
    }

    private FindActivityListResult convertToFindActivityListResult(PageListDTO<ActivityDTO> activityList) {
        log.info("convertToFindActivityListResult PageListDTO: {}",
                JacksonUtil.writeValueAsString(activityList));
        if (activityList == null){
            throw new ControllerException(ControllerErrorCodeConstants.FIND_ACTIVITY_LIST_ERROR);
        }
        FindActivityListResult result = new FindActivityListResult();
        result.setTotal(activityList.getTotal());
        result.setRecords(
                activityList.getRecords()
                .stream()
                .map(activityDTO -> {
                    FindActivityListResult.ActivityInfo activityInfo = new FindActivityListResult.ActivityInfo();
                    activityInfo.setActivityId(activityDTO.getActivityId());
                    activityInfo.setActivityName(activityDTO.getActivityName());
                    activityInfo.setDescription(activityDTO.getDescription());
                    activityInfo.setValid(activityDTO.valid());
                    return activityInfo;
                }).collect(Collectors.toList()));

        return result;
    }


    //查询活动详情信息
    @GetMapping("/detail/find")
    public CommonResult<GetActivityDetailResult> getActivityDetail(Long activityId) {
        log.info("getActivityDetail activityId: {}", activityId);
        ActivityDetailDTO activityDetailDTO = activityService.getActivityDetail(activityId);
        return CommonResult.success(converToGetActivityDetailResult(activityDetailDTO));
    }

    private GetActivityDetailResult converToGetActivityDetailResult(
            ActivityDetailDTO activityDetailDTO) {
        if (activityDetailDTO == null){
            throw new ControllerException(ControllerErrorCodeConstants.GET_ACTIVITY_DETAIL_ERROR);
        }
        GetActivityDetailResult result = new GetActivityDetailResult();
        result.setActivityId(activityDetailDTO.getActivityId());
        result.setActivityName(activityDetailDTO.getActivityName());
        result.setActivityDescription(activityDetailDTO.getActivityDescription());
        result.setValid(activityDetailDTO.valid());
        //抽奖顺序：先抽一等奖，再抽二等奖，最后抽三等奖
        result.setPrizeDTOList(activityDetailDTO.getPrizeDTOList().stream()
                .sorted(Comparator.comparingInt(prizeDTO->prizeDTO.getTiers().getCode()))
                .map(prizeDTO -> {
                    GetActivityDetailResult.Prize prize = new GetActivityDetailResult.Prize();
                    prize.setPrizeId(prizeDTO.getPrizeId());
                    prize.setName(prizeDTO.getName());
                    prize.setDescription(prizeDTO.getDescription());
                    prize.setPrice(prizeDTO.getPrice());
                    prize.setImageUrl(prizeDTO.getImageUrl());
                    prize.setTiers(prizeDTO.getTiers().getMessage());
                    prize.setPrizeAmount(prizeDTO.getPrizeAmount());
                    prize.setValid(prizeDTO.valid());

                    return prize;
                }).collect(Collectors.toList())
        );
        result.setUserDTOList(
                activityDetailDTO.getUserDTOList().stream()
                        .map(userDTO -> {
                            GetActivityDetailResult.User user = new GetActivityDetailResult.User();
                            user.setUserId(userDTO.getUserId());
                            user.setUserName(userDTO.getUserName());
                            user.setValid(userDTO.valid());
                            return user;
                        }).collect(Collectors.toList())
        );

        return result;
    }
}

