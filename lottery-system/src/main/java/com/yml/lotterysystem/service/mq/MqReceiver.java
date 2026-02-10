package com.yml.lotterysystem.service.mq;
import cn.hutool.core.date.DateUtil;
import com.yml.lotterysystem.common.utils.MailUtil;
import com.yml.lotterysystem.common.utils.SMSUtil;
import com.yml.lotterysystem.dao.dataobject.ActivityPrizeDO;
import com.yml.lotterysystem.dao.dataobject.WinningRecordDO;
import com.yml.lotterysystem.dao.mapper.ActivityPrizeMapper;
import com.yml.lotterysystem.dao.mapper.WinningRecordMapper;
import com.yml.lotterysystem.service.enums.ActivityStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityPrizeStatusEnum;
import com.yml.lotterysystem.service.enums.ActivityUserStatusEnum;
import com.yml.lotterysystem.common.exception.ServiceException;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import com.yml.lotterysystem.controller.param.DrawPrizeParam;
import com.yml.lotterysystem.service.DrawPrizeService;
import com.yml.lotterysystem.service.activitystatus.ActivityStatusManager;
import com.yml.lotterysystem.service.dto.ConvertActivityStatusDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.yml.lotterysystem.common.config.DirectRabbitConfig.QUEUE_NAME;

/**
 * User: YY_ang
 */
//监听器
@Component
@RabbitListener(queues = QUEUE_NAME)
public class MqReceiver {
    private static final Logger logger = LoggerFactory.getLogger(MqReceiver.class);

    @Autowired
    private DrawPrizeService drawPrizeService;

    @Autowired
    private ActivityStatusManager  activityStatusManager;

    @Autowired
    @Qualifier("asyncServiceExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private MailUtil mailUtil;

    @Autowired
    private SMSUtil smsUtil;

    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;

    @Autowired
    private WinningRecordMapper  winningRecordMapper;



    //处理消息
    @RabbitHandler
    public void process( Map<String, String> message) throws Exception {
        //成功接收到队列中的消息
        logger.info("MQ成功接收到消息， message:{}",
                JacksonUtil.writeValueAsString(message));
        String paramString = message.get("messageData");
        DrawPrizeParam param = JacksonUtil.readValue(paramString, DrawPrizeParam.class);
        logger.info("MQ解析后的参数 winningTime:{}", param.getWinningTime());
        //处理抽奖流程
        try{
            //1.校验抽奖请求是否有效
            if(!drawPrizeService.checkDrawPrize(param)){
                return;
            }


            //2.状态扭转处理(重要)设计模式
            statusConvert(param);

            //3.保存中间者名单
            List<WinningRecordDO> winningRecordDOList =
                    drawPrizeService.saveWinnerRecords(param);


            //4.通知中奖者（邮箱，短信）根据中奖者信息去发送
            //抽奖之后的后续流程，采用并发（异步处理）的方式
            syncExecute(winningRecordDOList);


        }catch (ServiceException e){
            logger.error("处理 MQ 消息异常！{}：{}",e.getCode(),e.getMessage(),e);
            //如果异常需要保证事务的一致性(回滚)，
            rollback(param);
            //抛出异常:消息重试（解决异常）
            throw e;

        }catch (Exception e){
            logger.error("处理 MQ 消息异常！",e);
            //如果异常需要保证事务的一致性(回滚)，
            rollback(param);
            //抛出异常
            throw e;

        }

    }

    //处理抽奖异常的回滚行为，恢复发生错误之前的库表状态
    private void rollback(DrawPrizeParam param) {

        //1.回滚状态：活动表，奖品表，人员表
        //状态是否需要回滚
        if(!statusNeedRollback(param)){
            //不需要：return
            return;
        }
        //需要回滚：回滚
        rollbackStatus(param);

        //2.回滚中奖者名单
        //是否需要回滚
        if (!winnerNeedRollback(param)){
            //不需要：return
            return;
        }
        //需要回滚：回滚
        rollbackWinner(param);

    }

    //回滚中奖记录：删除奖品下的中奖者
    private void rollbackWinner(DrawPrizeParam param) {
        drawPrizeService.deleteRecords(param.getActivityId(), param.getPrizeId());

    }

    private boolean winnerNeedRollback(DrawPrizeParam param) {
        //判断活动中的奖品是否存在中奖者
        int count = winningRecordMapper.countByAPId(param.getActivityId(),param.getPrizeId());

        return count > 0;
    }

    //回滚状态：活动表，奖品表，人员表
    private void rollbackStatus(DrawPrizeParam param) {
        //涉及状态的恢复：使用ActivityStatusManager
        ConvertActivityStatusDTO convertActivityStatusDTO = new ConvertActivityStatusDTO();
        convertActivityStatusDTO.setActivityId(param.getActivityId());
        convertActivityStatusDTO.setTargetActivityStatus(ActivityStatusEnum.RUNNING);
        convertActivityStatusDTO.setPrizeId(param.getPrizeId());
        convertActivityStatusDTO.setTargetPrizeStatus(ActivityPrizeStatusEnum.INIT);
        convertActivityStatusDTO.setUserIds(
                param.getWinnerList()
                        .stream()
                        .map(DrawPrizeParam.Winner::getUserId)
                .collect(Collectors.toList())
        );
        convertActivityStatusDTO.setTargetUserStatus(ActivityUserStatusEnum.INIT);

        activityStatusManager.rollbackHandlerEvent(convertActivityStatusDTO);
    }

    //判断状态是否需要回滚
    private boolean statusNeedRollback(DrawPrizeParam param) {
        //判断活动+奖品+人员表相关状态是否已经扭转（正常思路）
        //扭转状态时，保证了事务的一致性，要么全部扭转成功，要么全部不扭转（不包含活动）
        //因此，只要判断人员/奖品是否是否扭转过，就能判断出状态是否全部扭转
        //不能判断活动是否扭转过
        //结论：判断奖品状态是否扭转，就能判断出全部状态是否扭转
        ActivityPrizeDO activityPrizeDO = activityPrizeMapper
                .selectByAPId(param.getActivityId(), param.getPrizeId());
        //已经扭转，需要回滚
        return activityPrizeDO.getStatus()
                .equalsIgnoreCase(ActivityPrizeStatusEnum.COMPLETED.name());
    }

    //同步执行（并发）
    private void syncExecute(List<WinningRecordDO> winningRecordDOList) {
        //通过线程池threadPoolTaskExecutor

        //短信通知
        threadPoolTaskExecutor.execute(()->sendMessage(winningRecordDOList));

        //邮件通知
        threadPoolTaskExecutor.execute(()->sendMail(winningRecordDOList));
    }

    //发邮件
    private void sendMail(List<WinningRecordDO> winningRecordDOList) {
        if(CollectionUtils.isEmpty(winningRecordDOList)){
            logger.info("中奖列表为空，不用发邮件");
            return;
        }

        for (WinningRecordDO winningRecordDO : winningRecordDOList) {
            String context = "Hi，" + winningRecordDO.getWinnerName() + "。恭喜你在"
            + winningRecordDO.getActivityName() + "活动中获得"
//            + ActivityStatusEnum.forName(winningRecordDO.getPrizeTier()).getMessage()
            +winningRecordDO.getPrizeTier()
            + "：" + winningRecordDO.getPrizeName() + "。获奖时间为"
            + DateUtil.formatTime(winningRecordDO.getWinningTime()) + "，请尽快领 取您的奖励！";
            mailUtil.sendSampleMail(winningRecordDO.getWinnerEmail(),
                    "中奖通知邮件",context);
        }

    }

    //发短信
    private void sendMessage(List<WinningRecordDO> winningRecordDOList) {
        if(CollectionUtils.isEmpty(winningRecordDOList)){
            logger.info("中奖列表为空，不用发短信");
            return;
        }


        for (WinningRecordDO winningRecordDO : winningRecordDOList) {
            Map<String,String> map = new HashMap<>();
            map.put("name",winningRecordDO.getWinnerName());
            map.put("activityName",winningRecordDO.getActivityName());
//            map.put("prizeTiers",ActivityStatusEnum.forName(winningRecordDO.getPrizeTier()).getMessage());
            map.put("prizeTiers",winningRecordDO.getPrizeTier());
            map.put("prizeName",winningRecordDO.getPrizeName());
            map.put("winningTime",DateUtil.formatTime(winningRecordDO.getWinningTime()));
            smsUtil.sendMessage("vWgcSEdpLXBXWQ7U6mZsFcThz4UYqL",
                    winningRecordDO.getWinnerPhoneNumber().getValue(),
                    JacksonUtil.writeValueAsString(map));
        }
    }

    //状态扭转
    private void statusConvert(DrawPrizeParam param){
        ConvertActivityStatusDTO  convertActivityStatusDTO = new ConvertActivityStatusDTO();
        convertActivityStatusDTO.setActivityId(param.getActivityId());
        convertActivityStatusDTO.setTargetActivityStatus(ActivityStatusEnum.COMPLETED);
        convertActivityStatusDTO.setPrizeId(param.getPrizeId());
        convertActivityStatusDTO.setTargetPrizeStatus(ActivityPrizeStatusEnum.COMPLETED);
        convertActivityStatusDTO.setUserIds(
                param.getWinnerList().stream()
                        .map(DrawPrizeParam.Winner::getUserId)
                        .collect(Collectors.toList())
        );
        convertActivityStatusDTO.setTargetUserStatus(ActivityUserStatusEnum.COMPLETED);

        activityStatusManager.handlerEvent(convertActivityStatusDTO);
    }
//    private void statusConvert(DrawPrizeParam param) {
//        //问题：
//        //1.活动状态扭转有依赖性，导致代码维护性差
//        //2.状态扭转条件可能会扩展，当前写法，扩展性差，维护性也差
//        //3.代码的灵活性，扩展性，维护性差
//        //解决方案：设计模式（责任链设计模式，策略模式）
//
//
//        //活动:RUNNING-->COMPLETED 全部奖品抽完之后才改变状态
//        //奖品 ：INIT -->COMPLETED
//        //人员 ：INIT -->COMPLETED
//
//
//        //1.扭转奖品状态
//        //查询活动关联的奖品的信息
//        //条件判断是否符合扭转奖品状态：判断当前状态是否是COMPLETED，如果是，不要扭转
//
//        //2.扭转人员状态
//        //查询活动关联的人员的信息
//        //条件判断是否符合扭转人员状态：判断当前状态是否是COMPLETED，如果是，不要扭转
//
//
//        //3.扭转活动状态（必须在扭转奖品状态之后完成）
//        //查询活动信息
//        //条件判断是否符合扭转活动状态：判断当前状态是否是COMPLETED，如果是，不要扭转，全部奖品抽完之后，才改变状态
//
//        //4.更新活动完整信息的缓存
//    }

}
