package com.yml.lotterysystem.dao.mapper;

import com.yml.lotterysystem.dao.dataobject.PrizeDO;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * User: YY_ang
 */
@Mapper
public interface PrizeMapper {

    @Insert("insert into prize(name,description,price,image_url)" +
            " values(#{name},#{description},#{price},#{imageUrl})")
    @Options(useGeneratedKeys = true, keyColumn = "id", keyProperty = "id")
    Long insertPrize(PrizeDO prizeDO);

    @Select("select count(1) from prize")
    int count();

    @Select("select * from prize order by id desc limit #{offset},#{pageSize}")
    List<PrizeDO> selectPrizeList(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    @Select("<script> " +
        " select id from prize " +
        " <where> " +
        "  <choose> " +
        "    <when test='items != null and items.size() > 0'> " +
        "      id in " +
        "      <foreach item='item' collection='items' open='(' separator=',' close=')'> " +
        "        #{item} " +
        "      </foreach> " +
        "    </when> " +
        "    <otherwise> " +
        "      1 = 0 " + // 如果列表为空，确保 SQL 语法正确且查询不到结果
        "    </otherwise> " +
        "  </choose> " +
        " </where> " +
        " </script>")
    List<Long> selectExistByIds(@Param("items") List<Long> ids);


        @Select("<script> " +
            " select * from prize " +
            " <where> " +
            "  <choose> " +
            "    <when test='items != null and items.size() > 0'> " +
            "      id in " +
            "      <foreach item='item' collection='items' open='(' separator=',' close=')'> " +
            "        #{item} " +
            "      </foreach> " +
            "    </when> " +
            "    <otherwise> " +
            "      1 = 0 " +
            "    </otherwise> " +
            "  </choose> " +
            " </where> " +
            " </script>")
    List<PrizeDO> batchSelectByIds(@Param("items") List<Long> ids);


    @Select("select * from prize where id = #{prizeId}")
    PrizeDO selectById(@Param("prizeId")Long prizeId);
}




















