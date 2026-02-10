package com.yml.lotterysystem.dao.mapper;

import com.yml.lotterysystem.dao.dataobject.WinningRecordDO;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * User: YY_ang
 */
@Mapper
public interface WinningRecordMapper {
    /**
     * 批量插入中奖记录
     *
     * @param winningRecordDOList
     */

    @Insert("<script>" +
            "<if test='items != null and items.size() > 0'>" +
            "INSERT INTO winning_record" +
            "(activity_id,activity_name," +
            " prize_id, prize_name, prize_tier," +
            " winner_email," +
            " winner_id,winner_name,winner_phone_number,winning_time)" +
            "VALUES" +
            "<foreach collection='items' item='item' separator=','>" +
            "(#{item.activityId}, #{item.activityName}," +
            " #{item.prizeId}, #{item.prizeName}, #{item.prizeTier}, #{item.winnerEmail}," +
            " #{item.winnerId}, #{item.winnerName}, #{item.winnerPhoneNumber}, #{item.winningTime,jdbcType=TIMESTAMP})" +
            "</foreach>" +
            "</if>" +
            "</script>")
    @Options(useGeneratedKeys = true,  keyProperty ="id" ,keyColumn = "id")
    int batchInsert(@Param("items") List<WinningRecordDO> winningRecordDOList);


    /**
     * 根据活动ID查询中奖记录
     *
     * @param activityId
     * @return
     */
    @Select("SELECT id, activity_id, activity_name, prize_id, prize_name, prize_tier, " +
            "winner_email, winner_id, winner_name, winner_phone_number, winning_time, " +
            "gmt_create, gmt_modified " +
            "FROM winning_record WHERE activity_id = #{activityId}")
    List<WinningRecordDO> selectByActivityId(@Param("activityId") Long activityId);


    @Select("select count(1) from winning_record where activity_id = #{activityId} and prize_id = #{prizeId}")
    int countByAPId(@Param("activityId") Long activityId,@Param("prizeId") Long prizeId);

    @Delete("<script> " +
            "delete from winning_record " +
            "where activity_id = #{activityId}" +
            " <if test=\"prizeId != null\">" +
            " and prize_id = #{prizeId}" +
            " </if> " +
            " </script>")
    void deleteRecords(@Param("activityId") Long activityId,@Param("prizeId") Long prizeId);


    @Select("<script> " +
            "select id, activity_id, activity_name, prize_id, prize_name, prize_tier, " +
            "winner_email, winner_id, winner_name, winner_phone_number, winning_time, " +
            "gmt_create, gmt_modified " +
            "from winning_record " +
            "where activity_id = #{activityId}" +
            " <if test=\"prizeId != null\">" +
            " and prize_id = #{prizeId}" +
            " </if> " +
            " </script>")
    List<WinningRecordDO> selectByActivityIdOrPrizeId(
            @Param("activityId") Long activityId,
            @Param("prizeId") Long prizeId);
}


























