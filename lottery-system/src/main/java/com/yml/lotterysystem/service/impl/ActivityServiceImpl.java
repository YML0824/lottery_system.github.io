package com.yml.lotterysystem.service.impl;

import com.yml.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ServiceException;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import com.yml.lotterysystem.common.utils.RedisUtil;
import com.yml.lotterysystem.controller.param.CreateActivityParam;
import com.yml.lotterysystem.controller.param.CreatePrizeByActivityParam;
import com.yml.lotterysystem.controller.param.CreateUserByActivityParam;
import com.yml.lotterysystem.controller.param.PageParam;
import com.yml.lotterysystem.dao.dataobject.ActivityDO;
import com.yml.lotterysystem.dao.dataobject.ActivityPrizeDO;
import com.yml.lotterysystem.dao.dataobject.ActivityUserDO;
import com.yml.lotterysystem.dao.dataobject.PrizeDO;
import com.yml.lotterysystem.dao.mapper.*;
import com.yml.lotterysystem.service.ActivityService;
import com.yml.lotterysystem.service.dto.ActivityDTO;
import com.yml.lotterysystem.service.dto.ActivityDetailDTO;
import com.yml.lotterysystem.service.dto.CreateActivityDTO;
import com.yml.lotterysystem.service.dto.PageListDTO;
import com.yml.lotterysystem.service.enums.ActivityPrizeStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import com.yml.lotterysystem.service.enums.ActivityStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityUserStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
@Slf4j
@Service
public class ActivityServiceImpl implements ActivityService {

    //活动缓存前缀，为了区分业务
    private final String ACTIVITY_PREFIX = "ACTIVITY_";

    //活动缓存过期时间
    private final Long ACTIVITY_TIME_OUT = 60 * 60 * 24 * 3L;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PrizeMapper prizeMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;

    @Autowired
    private ActivityUserMapper activityUserMapper;

    @Autowired
    private RedisUtil redisUtil;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateActivityDTO createActivity(CreateActivityParam param) {
        // 第一步：校验活动信息是否符合业务规则（用户存在、奖品存在、人数合理等）
        checkActivityInfo(param);

        // 第二步：创建活动基本信息并保存到数据库
        ActivityDO  activityDO = new ActivityDO();
        // 设置活动名称
        activityDO.setActivityName(param.getActivityName());
        // 设置活动描述
        activityDO.setDescription(param.getDescription());
        // 设置活动状态为"进行中"
        activityDO.setStatus(ActivityStatusEnum.RUNNING.name());
        // 插入活动记录到数据库，插入后activityDO会自动获得生成的活动ID
        activityMapper.insert(activityDO);

        // 第三步：保存活动关联的奖品信息
        // 获取前端传来的奖品参数列表
        List<CreatePrizeByActivityParam> prizeParams = param.getActivityPrizeList();
        // 使用Stream流将奖品参数转换为数据库实体对象
        List<ActivityPrizeDO> activityPrizeDOList = prizeParams.stream()
                .map(prizeParam->{
                    // 创建活动-奖品关联对象
                    ActivityPrizeDO activityPrizeDO = new ActivityPrizeDO();
                    // 设置关联的活动ID
                    activityPrizeDO.setActivityId(activityDO.getId());
                    // 设置奖品ID
                    activityPrizeDO.setPrizeId(prizeParam.getPrizeId());
                    // 设置该奖品在活动中的数量
                    activityPrizeDO.setPrizeAmount(prizeParam.getPrizeAmount());
                    // 设置奖品等级（一等奖、二等奖等）
                    activityPrizeDO.setPrizeTiers(prizeParam.getPrizeTiers());
                    // 设置奖品状态为"初始化"
                    activityPrizeDO.setStatus(ActivityPrizeStatusEnum.INIT.name());
                    return activityPrizeDO;
                }).collect(Collectors.toList());
        // 批量插入活动-奖品关联记录
        activityPrizeMapper.batchInsert(activityPrizeDOList);

        // 第四步：保存活动关联的参与人员信息
        // 获取前端传来的用户参数列表
        List<CreateUserByActivityParam> userParams = param.getActivityUserList();
        // 使用Stream流将用户参数转换为数据库实体对象
        List<ActivityUserDO> activityUserDOList = userParams.stream()
                .map(userParam ->{
                    // 创建活动-用户关联对象
                    ActivityUserDO activityUserDO = new ActivityUserDO();
                    // 设置关联的活动ID
                    activityUserDO.setActivityId(activityDO.getId());
                    // 设置用户ID
                    activityUserDO.setUserId(userParam.getUserId());
                    // 设置用户名称
                    activityUserDO.setUserName(userParam.getUserName());
                    // 设置用户状态为"初始化"（表示还未抽奖）
                    activityUserDO.setStatus(ActivityUserStatusEnum.INIT.name());
                    return activityUserDO;
                }).collect(Collectors.toList());
        // 批量插入活动-用户关联记录
        activityUserMapper.batchInsert(activityUserDOList);


        // 首先需要查询奖品的详细信息（名称、描述、图片等）
        // 从奖品参数列表中提取所有的奖品ID
        List<Long> prizeIds = param.getActivityPrizeList().stream()
                .map(CreatePrizeByActivityParam::getPrizeId)
                .distinct() // 去除重复的奖品ID
                .collect(Collectors.toList());
        // 根据奖品ID列表批量查询奖品的完整信息
        List<PrizeDO> prizeDOList = prizeMapper.batchSelectByIds(prizeIds);

        // 第六步：将活动、用户、奖品信息整合成一个完整的DTO对象
        ActivityDetailDTO activityDetailDTO = convertToActivityDetailDTO(activityDO,activityUserDOList,
                activityPrizeDOList,prizeDOList);
        cacheActivity(activityDetailDTO);

        //构造返回
        CreateActivityDTO createActivityDTO = new CreateActivityDTO();
        createActivityDTO.setActivityId(activityDO.getId());
        return createActivityDTO;

    }

    @Override
    public PageListDTO<ActivityDTO> findActivityList(PageParam pageParam) {
        //获取总量
        int total = activityMapper.count();

        //获取当前页列表
        List<ActivityDO> activityDOList = activityMapper
                .selectActivityList(pageParam.getOffset(), pageParam.getPageSize());
        List<ActivityDTO> activityDTOList = activityDOList.stream()
                .map(activityDO -> {
                    ActivityDTO activityDTO = new ActivityDTO();
                    activityDTO.setActivityId(activityDO.getId());
                    activityDTO.setActivityName(activityDO.getActivityName());
                    activityDTO.setDescription(activityDO.getDescription());
                    activityDTO.setStatus(ActivityStatusEnum.forName(activityDO.getStatus()));
                    return activityDTO;
                }).collect(Collectors.toList());
        return new PageListDTO<>(total, activityDTOList);
    }

    @Override
    public ActivityDetailDTO getActivityDetail(Long activityId) {
        if(activityId == null){
            log.warn("查询活动详细信息失败， activityId is 空");
           return null;
        }
        //查询redis
        ActivityDetailDTO detailDTO = getActivityFromCache(activityId);
        if(detailDTO != null){
            log.info("查询活动详细信息成功 detailDTO: {}",
                    JacksonUtil.writeValueAsString(detailDTO));
            return detailDTO;
        }
        //如果redis不存在，查表
        //活动表
        ActivityDO activityDO =  activityMapper.selectById(activityId);

        //活动奖品表
        List<ActivityPrizeDO> activityPrizeDOList =  activityPrizeMapper.selectByActivityId(activityId);

        //活动人员表
        List<ActivityUserDO> activityUserDOList = activityUserMapper.selectByActivityId(activityId);

        //奖品表:先获取要查询的奖品id
        List<Long> prizeIds =  activityPrizeDOList.stream()
                .map(ActivityPrizeDO::getPrizeId)
                .collect(Collectors.toList());
        List<PrizeDO> prizeDOList = prizeMapper.batchSelectByIds(prizeIds);

        //整合活动详细信息存放redis
        detailDTO  = convertToActivityDetailDTO(
                activityDO,
                activityUserDOList,
                activityPrizeDOList,
                prizeDOList);
        cacheActivity(detailDTO);
        //返回
        return detailDTO;
    }

    @Override
    public void cacheActivity(Long activityId) {
        if(activityId == null){
            log.warn("要缓存的活动ID为空！");
            throw new ServiceException(ServiceErrorCodeConstants.CACHE_ACTIVITY_ID_IS_EMPTY);
        }
        //查询表数据：活动表、关联奖品表、关联人员表、奖品信息表
        ActivityDO activityDO =  activityMapper.selectById(activityId);
        if(activityDO == null){
            log.warn("要缓存的活动ID有误！");
            throw new ServiceException(ServiceErrorCodeConstants.CACHE_ACTIVITY_ID_ERROR);
        }
        //活动奖品表
        List<ActivityPrizeDO> activityPrizeDOList =  activityPrizeMapper.selectByActivityId(activityId);

        //活动人员表
        List<ActivityUserDO> activityUserDOList = activityUserMapper.selectByActivityId(activityId);

        //奖品表:先获取要查询的奖品id
        List<Long> prizeIds =  activityPrizeDOList.stream()
                .map(ActivityPrizeDO::getPrizeId)
                .collect(Collectors.toList());
        List<PrizeDO> prizeDOList = prizeMapper.batchSelectByIds(prizeIds);

        //整合活动详细信息存放redis
        cacheActivity(convertToActivityDetailDTO(
                activityDO,
                activityUserDOList,
                activityPrizeDOList,
                prizeDOList));


    }

    // 整合完整的活动信息，准备存放到Redis缓存中 ActivityDetailDTO
    private void cacheActivity(ActivityDetailDTO activityDetailDTO) {
        //key: activityId(ACTIVITY_12)
        //value: ActivityDetailDTO(json)
        if (activityDetailDTO == null ||activityDetailDTO.getActivityId() == null) {
            log.warn("要缓存的活动信息不存在！");
            return;
        }
        try{
            redisUtil.set(ACTIVITY_PREFIX+activityDetailDTO.getActivityId(),
                    JacksonUtil.writeValueAsString(activityDetailDTO),
                    ACTIVITY_TIME_OUT);
        }catch (Exception e){
            log.error("缓存活动信息失败,ActivityDetailDTO={}", JacksonUtil.writeValueAsString(activityDetailDTO),e);
        }


    }
    //根据活动id从缓存中获取活动信息
    private ActivityDetailDTO getActivityFromCache(Long activityId) {
        if (activityId == null) {
            log.warn("获取缓存活动数据的activityId为空，无法从缓存中获取活动信息！");
            return null;
        }
        try{
            if(!StringUtils.hasText(redisUtil.get(ACTIVITY_PREFIX+activityId))){
                log.info("获取缓存活动数据的activityId为空，无法从缓存中获取活动信息！key={}", ACTIVITY_PREFIX+activityId);
                return null;
            }
            return JacksonUtil.readValue(redisUtil.get(ACTIVITY_PREFIX+activityId), ActivityDetailDTO.class);
        }catch (Exception e){
            log.error("从缓存中获取活动信息失败，key={}", ACTIVITY_PREFIX+activityId, e);
            return null;
        }
    }

    //根据基本的DO整合完整的活动信息ActivityDetailDTO
    private ActivityDetailDTO convertToActivityDetailDTO(ActivityDO activityDO,
                                                         List<ActivityUserDO> activityUserDOList,
                                                         List<ActivityPrizeDO> activityPrizeDOList,
                                                         List<PrizeDO> prizeDOList) {
        // 创建活动详情DTO对象，用于返回给前端
        ActivityDetailDTO activityDetailDTO = new ActivityDetailDTO();
        // 设置活动ID
        activityDetailDTO.setActivityId(activityDO.getId());
        // 设置活动名称
        activityDetailDTO.setActivityName(activityDO.getActivityName());
        // 设置活动描述
        activityDetailDTO.setActivityDescription(activityDO.getDescription());
        // 将活动状态字符串转换为枚举类型
        activityDetailDTO.setStatus(ActivityStatusEnum.forName(activityDO.getStatus()));


        // 处理奖品列表：需要将活动-奖品关联信息和奖品基本信息合并
        // activityPrizeDO包含：奖品ID、数量、状态等活动相关信息
        // prizeDO包含：奖品名称、描述、价格、图片等基本信息
        List<ActivityDetailDTO.PrizeDTO> prizeDTOLists = activityPrizeDOList
                .stream()
                .map(activityPrizeDO -> {
                    // 创建奖品DTO对象
                    ActivityDetailDTO.PrizeDTO prizeDTO = new ActivityDetailDTO.PrizeDTO();
                    // 设置奖品ID
                    prizeDTO.setPrizeId(activityPrizeDO.getPrizeId());
                    // 从奖品列表中找到当前奖品ID对应的奖品详细信息
                    Optional<PrizeDO> optionalPrizeDO = prizeDOList.stream()
                            .filter(prizeDO -> prizeDO.getId().equals(activityPrizeDO.getPrizeId()))
                            .findFirst();
                    // 如果找到了对应的奖品信息，则填充奖品的基本属性
                    optionalPrizeDO.ifPresent(prizeDO -> {
                        // 设置奖品名称
                        prizeDTO.setName(prizeDO.getName());
                        // 设置奖品描述
                        prizeDTO.setDescription(prizeDO.getDescription());
                        // 设置奖品价格
                        prizeDTO.setPrice(prizeDO.getPrice());
                        // 设置奖品图片URL
                        prizeDTO.setImageUrl(prizeDO.getImageUrl());
                    });
                    // 设置奖品等级（一等奖、二等奖等）
                    prizeDTO.setTiers(ActivityPrizeTiersEnum.forName(activityPrizeDO.getPrizeTiers()) );
                    // 设置奖品数量
                    prizeDTO.setPrizeAmount(activityPrizeDO.getPrizeAmount());
                    // 设置奖品状态
                    prizeDTO.setStatus(ActivityPrizeStatusEnum.forName(activityPrizeDO.getStatus()));
                    return prizeDTO;
                }).collect(Collectors.toList());
        // 将奖品列表设置到活动详情中
        activityDetailDTO.setPrizeDTOList(prizeDTOLists);

        // 处理用户列表：将活动-用户关联信息转换为DTO
        List<ActivityDetailDTO.UserDTO> userDTOList = activityUserDOList.stream()
                .map(auDO -> {
                    // 创建用户DTO对象
                    ActivityDetailDTO.UserDTO userDTO = new ActivityDetailDTO.UserDTO();
                    // 设置用户ID
                    userDTO.setUserId(auDO.getUserId());
                    // 设置用户名称
                    userDTO.setUserName(auDO.getUserName());
                    // 设置用户状态（初始化、已抽奖等）
                    userDTO.setStatus(ActivityUserStatusEnum.forName(auDO.getStatus()));
                    return userDTO;
                }).collect(Collectors.toList());
        // 将用户列表设置到活动详情中
        activityDetailDTO.setUserDTOList(userDTOList);
        // 返回完整的活动详情对象
        return  activityDetailDTO;

    }

    private void checkActivityInfo(CreateActivityParam param) {
        // 校验1：参数不能为空
        if(param == null){
            throw new ServiceException(ServiceErrorCodeConstants.CREATE_ACTIVITY_INFO_IS_EMPTY);
        }

        // 校验2：验证参与用户ID在用户表中是否存在
        // 从参数中提取所有的用户ID
        List<Long> userIds = param.getActivityUserList()
                .stream()
                .map(CreateUserByActivityParam::getUserId)
                .distinct() // 去除重复的用户ID
                .collect(Collectors.toList());

        // 查询数据库中存在的用户ID列表
        List<Long> existUserIds = userMapper.selectExistByIds(userIds);
        if(CollectionUtils.isEmpty(existUserIds)){
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_USER_ID_NOT_EXIST);
        }
        // 遍历所有用户ID，检查是否都存在于数据库中
        userIds.forEach(id ->{
            if (!existUserIds.contains(id)) {
                // 如果某个用户ID不存在，抛出异常
                throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_USER_ID_NOT_EXIST);
            }
        });

        // 校验3：验证奖品ID在奖品表中是否存在
        // 从参数中提取所有的奖品ID
        List<Long> prizeIds = param.getActivityPrizeList()
                .stream()
                .map(CreatePrizeByActivityParam::getPrizeId)
                .distinct() // 去除重复的奖品ID
                .collect(Collectors.toList());

        // 查询数据库中存在的奖品ID列表
        List<Long> existPrizeIds = prizeMapper.selectExistByIds(prizeIds);
        if(CollectionUtils.isEmpty(existPrizeIds)){
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_ID_NOT_EXIST);
        }
        // 遍历所有奖品ID，检查是否都存在于数据库中
        prizeIds.forEach(id ->{
            if (!existPrizeIds.contains(id)) {
                // 如果某个奖品ID不存在，抛出异常
                throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_ID_NOT_EXIST);
            }
        });

        // 校验4：验证参与人数是否大于等于奖品总数量（确保有足够的人参与抽奖）
        // 获取参与用户的数量
        int userAmount = param.getActivityUserList().size();
        // 计算所有奖品的总数量
        long prizeAmount = param.getActivityPrizeList()
                .stream()
                .mapToLong(CreatePrizeByActivityParam::getPrizeAmount)
                .sum();
        // 如果人数少于奖品数量，抛出异常
        if (userAmount < prizeAmount) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_USER_AMOUNT_ERROR);
        }

        // 校验5：验证活动奖品等级是否有效（是否是系统支持的奖品等级）
        param.getActivityPrizeList().forEach(prize->{
            // 尝试将奖品等级字符串转换为枚举，如果返回null说明等级无效
            if(ActivityPrizeTiersEnum.forName(prize.getPrizeTiers()) == null){
                throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_TIERS_ERROR);
            }
        });

    }
}