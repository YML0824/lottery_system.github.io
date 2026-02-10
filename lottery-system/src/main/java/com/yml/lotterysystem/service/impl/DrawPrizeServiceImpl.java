package com.yml.lotterysystem.service.impl;

import com.yml.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ServiceException;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import com.yml.lotterysystem.common.utils.RedisUtil;
import com.yml.lotterysystem.controller.param.DrawPrizeParam;
import com.yml.lotterysystem.controller.param.ShowWinningRecordsParam;
import com.yml.lotterysystem.dao.dataobject.*;
import com.yml.lotterysystem.dao.mapper.*;
import com.yml.lotterysystem.service.DrawPrizeService;
import com.yml.lotterysystem.service.dto.WinningRecordDTO;
import com.yml.lotterysystem.service.enums.ActivityPrizeStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import com.yml.lotterysystem.service.enums.ActivityStatusEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import java.util.*;
import java.util.stream.Collectors;
import static com.yml.lotterysystem.common.config.DirectRabbitConfig.EXCHANGE_NAME;
import static com.yml.lotterysystem.common.config.DirectRabbitConfig.ROUTING;

/**
 * User: YY_ang
 */
@Service
public class DrawPrizeServiceImpl implements DrawPrizeService {
    private static final Logger logger = LoggerFactory.getLogger(DrawPrizeServiceImpl.class);

    private final Long WINNING_RECORDS_TIMEOUT = 60 * 60 * 24 * 2L; // 2 days

    private final String  WINNING_RECORDS_PREFIX = "WINNING_RECORDS_";

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PrizeMapper prizeMapper;

    @Autowired
    private WinningRecordMapper winningRecordMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void drawPrize(DrawPrizeParam param) {
        logger.info("drawPrize 接收到的参数 winningTime:{}", param.getWinningTime());
        Map<String, String> map = new HashMap<>();
        map.put("messageId",String.valueOf(UUID.randomUUID()));
        map.put("messageData", JacksonUtil.writeValueAsString(param));
        //发消息:交互机 绑定的Key 消息体
        rabbitTemplate.convertAndSend(EXCHANGE_NAME,ROUTING,map);
        logger.info("mq消息发送成功map={}",JacksonUtil.writeValueAsString(map));
    }

    @Override
    public Boolean checkDrawPrize(DrawPrizeParam param) {
        ActivityDO  activityDO = activityMapper.selectById(param.getActivityId());
        //奖品是否存在可以从activity_prize 查，原因是保存activity做了本地事务，保证一致性
        ActivityPrizeDO activityPrizeDO = activityPrizeMapper.selectByAPId(
                param.getActivityId(),
                param.getPrizeId());
        //判断活动或者奖品是否存在
        if(activityDO == null||activityPrizeDO ==null ){
            //throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_OR_PRIZE_TIS_EMPTY);
            logger.info("校验抽奖请求失败! 失败原因：{}",ServiceErrorCodeConstants.ACTIVITY_OR_PRIZE_TIS_EMPTY.getMsg());
            return false;
        }
        //然后判断活动是否有效
        if(activityDO.getStatus().equalsIgnoreCase(ActivityStatusEnum.COMPLETED.name())){
            //throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_COMPLETED);
            logger.info("校验抽奖请求失败! 失败原因：{}",ServiceErrorCodeConstants.ACTIVITY_COMPLETED.getMsg());
            return false;
        }

        //判断奖品是否有效
        if(activityPrizeDO.getStatus().equalsIgnoreCase(ActivityPrizeStatusEnum.COMPLETED.name())){
            //throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_COMPLETED);
            logger.info("校验抽奖请求失败! 失败原因：{}",ServiceErrorCodeConstants.ACTIVITY_PRIZE_COMPLETED.getMsg());
            return false;
        }

        //中奖者人数是否和设置奖品数量一致
        if(activityPrizeDO.getPrizeAmount() != param.getWinnerList().size()){
            //throw new ServiceException(ServiceErrorCodeConstants.WINNER_PRIZE_AMOUNT_ERROR);
            logger.info("校验抽奖请求失败! 失败原因：{}",ServiceErrorCodeConstants.WINNER_PRIZE_AMOUNT_ERROR.getMsg());
             return false;
        }
        return true;
    }

    //保存中奖者名单
    @Override
    public List<WinningRecordDO> saveWinnerRecords(DrawPrizeParam param) {

        //查询相关的信息：活动信息 奖品信息 中奖者信息 活动关联奖品表
        ActivityDO activityDO = activityMapper.selectById(param.getActivityId());
        List<UserDO> userDOList = userMapper.batchSelectByIds(
                param.getWinnerList()
                        .stream()
                        .map(DrawPrizeParam.Winner::getUserId)
                        .collect(Collectors.toList())
        );
        PrizeDO prizeDO = prizeMapper.selectById(param.getPrizeId());
        ActivityPrizeDO activityPrizeDO =
                activityPrizeMapper.selectByAPId(param.getActivityId(), param.getPrizeId());

        //构造中奖者记录,保存
        List<WinningRecordDO> winningRecordDOList = userDOList.stream()
                .map(userDO -> {
                    WinningRecordDO winningRecordDO = new WinningRecordDO();
                    winningRecordDO.setActivityId(activityDO.getId());
                    winningRecordDO.setActivityName(activityDO.getActivityName());
                    winningRecordDO.setPrizeId(prizeDO.getId());
                    winningRecordDO.setPrizeName(prizeDO.getName());
                    winningRecordDO.setPrizeTier(activityPrizeDO.getPrizeTiers());
                    winningRecordDO.setWinnerId(userDO.getId());
                    winningRecordDO.setWinnerName(userDO.getUserName());
                    winningRecordDO.setWinnerEmail(userDO.getEmail());
                    winningRecordDO.setWinnerPhoneNumber(userDO.getPhoneNumber());
                    winningRecordDO.setWinningTime(param.getWinningTime());
                    logger.info("设置中奖时间 winnerId:{}, winnerTime:{}", userDO.getId(), winningRecordDO.getWinningTime());
                    return winningRecordDO;
                }).collect(Collectors.toList());

        winningRecordMapper.batchInsert(winningRecordDOList);
        logger.info("数据库插入后的中奖记录:{}", JacksonUtil.writeValueAsString(winningRecordDOList));



        //缓存中奖者记录
        //1.缓存奖品维度的中奖记录（winningRecord_activityId_prizeId,winningRecordDOList（奖品维度的中奖名单））
        cacheWinningRecords(param.getActivityId()+"_"+ param.getPrizeId(),
                winningRecordDOList,
                WINNING_RECORDS_TIMEOUT);





        //2.缓存活动维度的中奖记录（winningRecord_activityId,winningRecordDOList(活动维度的中奖名单)）
        //当活动已完成再去存放活动维度中奖记录
        if(activityDO.getStatus().equalsIgnoreCase(ActivityStatusEnum.COMPLETED.name())){
            //查询活动维度的全部的中奖记录
            List<WinningRecordDO> alllist =
                    winningRecordMapper.selectByActivityId(param.getActivityId());
            cacheWinningRecords(String.valueOf(param.getActivityId()),
                    alllist,
                    WINNING_RECORDS_TIMEOUT);
        }

        return winningRecordDOList;

    }

    @Override
    public void deleteRecords(Long activityId, Long prizeId) {
        //删除记录表
        if(activityId == null ){
            logger.warn("要删除中奖记录相关的活动Id空！");
            return;
        }
        winningRecordMapper.deleteRecords(activityId,prizeId);

        //删除缓存（奖品维度，活动维度）
        if(prizeId == null){
            deleteWinningRecords(activityId+"_"+ prizeId);
        }
        deleteWinningRecords(String.valueOf(activityId));
    }

    @Override
    public List<WinningRecordDTO> getRecords(ShowWinningRecordsParam param) {
        //先查询Redis:奖品，活动
        String key = null == param.getPrizeId() ?
                String.valueOf(param.getActivityId()) :
                param.getActivityId() + "_" + param.getPrizeId();
        logger.info("查询中奖记录，key:{}", key);
        List<WinningRecordDO> winningRecordDOList = getWinningRecords(key);
        if (!CollectionUtils.isEmpty(winningRecordDOList)){
            logger.info("从Redis获取到中奖记录，数量:{}", winningRecordDOList.size());
            return convertToWinningRecordDTOList(winningRecordDOList);
        }
        //如果Redis不存在，查询数据库
        logger.info("Redis缓存不存在，查询数据库");
        winningRecordDOList =  winningRecordMapper.selectByActivityIdOrPrizeId(
                param.getActivityId(),param.getPrizeId());
        logger.info("从数据库查询到的中奖记录:{}", JacksonUtil.writeValueAsString(winningRecordDOList));
        //存放记录到Redis
        if (CollectionUtils.isEmpty(winningRecordDOList)){
            logger.info("查询的中奖记录为空！Param：{}",
                    JacksonUtil.writeValueAsString(param));
            return Arrays.asList();
        }
        cacheWinningRecords(key,winningRecordDOList,WINNING_RECORDS_TIMEOUT);

        return convertToWinningRecordDTOList(winningRecordDOList);
    }

    private List<WinningRecordDTO> convertToWinningRecordDTOList(
            List<WinningRecordDO> winningRecordDOList) {

        if (CollectionUtils.isEmpty(winningRecordDOList)){
            return Arrays.asList();
        }
        return winningRecordDOList.stream().map(winningRecordDO -> {
            WinningRecordDTO winningRecordDTO = new WinningRecordDTO();
            winningRecordDTO.setWinnerId(winningRecordDO.getWinnerId());
            winningRecordDTO.setWinnerName(winningRecordDO.getWinnerName());
            winningRecordDTO.setPrizeName(winningRecordDO.getPrizeName());
            winningRecordDTO.setPrizeTier(
                    ActivityPrizeTiersEnum.forName(winningRecordDO.getPrizeTier()).getMessage());
            winningRecordDTO.setWinningTime(winningRecordDO.getWinningTime());
            return winningRecordDTO;
        }).collect(Collectors.toList());
    }

    //删除缓存的中奖记录
    private void deleteWinningRecords(String key) {
        try{
            if (redisUtil.hasKey(WINNING_RECORDS_PREFIX + key)) {

                redisUtil.delete(WINNING_RECORDS_PREFIX + key);
            }

        }catch (Exception e){
            logger.error("删除的中奖记录缓存异常key:{}",key);
        }
    }

    //缓存中奖记录
    private void cacheWinningRecords(String key,
                                     List<WinningRecordDO> winningRecordDOList,
                                     Long time) {
            String s = "";
            try{

                if(!StringUtils.hasText(key) || CollectionUtils.isEmpty(winningRecordDOList)){
                    logger.error("缓存中奖记录参数异常 ! key{},value{}",  key,
                            JacksonUtil.writeValueAsString(winningRecordDOList));
                    return;
                }
                 s = JacksonUtil.writeValueAsString(winningRecordDOList);
                redisUtil.set(WINNING_RECORDS_PREFIX + key,
                        s,
                        time);
            }catch (Exception e){
                logger.error("缓存中奖记录异常 ! key{},value{}", WINNING_RECORDS_PREFIX + key, s);
            }

    }

    //获取中奖记录
    private List<WinningRecordDO> getWinningRecords(String key) {
        try{
            if(!StringUtils.hasText(key)){
                logger.error("要查询的中奖记录key为空！");
                return Arrays.asList();
            }
            String s = redisUtil.get(WINNING_RECORDS_PREFIX + key);
            if(!StringUtils.hasText(s)){
                logger.info("Redis缓存为空，key:{}", WINNING_RECORDS_PREFIX + key);
                return Arrays.asList();
            }
            logger.info("从Redis读取到的数据:{}", s);
            List<WinningRecordDO> result = JacksonUtil.readListValue(s, WinningRecordDO.class);
            logger.info("反序列化后的中奖记录:{}", JacksonUtil.writeValueAsString(result));
            return result;
        }catch (Exception e){
            logger.error("获取中奖记录异常 ! key{}", WINNING_RECORDS_PREFIX + key, e);
            return Arrays.asList();
        }
    }


}
