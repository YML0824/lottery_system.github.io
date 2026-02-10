package com.yml.lotterysystem.dao.mapper;

import com.yml.lotterysystem.dao.dataobject.Encrypt;
import com.yml.lotterysystem.dao.dataobject.UserDO;
import jakarta.validation.constraints.NotBlank;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * User: YY_ang
 */
@Mapper
public interface UserMapper {

    //查询邮箱绑定的人数
    @Select("select count(*) from user where email = #{email}")
    Integer countByMail(@Param("email") String email);

    @Select("select count(*) from user where phone_number = #{phoneNumber}")
    Integer countByPhone(@Param("phoneNumber") @NotBlank(message = "用户电话不能为空！") Encrypt phoneNumber);

    @Insert("insert into user (user_name ,email,phone_number,password,identity) " +
            " VALUES (#{userName},#{email},#{phoneNumber},#{password},#{identity})")
    @Options(useGeneratedKeys = true, keyProperty = "id",keyColumn = "id")
    void insert(UserDO userDO);

    @Select("select * from user where email = #{email}")
    UserDO selectByMail(@Param("email") @org.hibernate.validator.constraints.NotBlank(message = "手机或邮箱不能为空！") String email);


    @Select("select * from user where phone_number = #{phoneNumber}")
    UserDO selectByPhoneNumber(@Param("phoneNumber") Encrypt phoneNumber);


    @Select("<script> " +
            "select * from user " +
            " <if test = \"identity != null\"> " +
            "    where identity = #{identity} " +
            " </if> " +
            " order by id desc" +
            " </script> ")
    List<UserDO> selectUserListByIdentity(@Param("identity") String identity);


    //查询id列表中存在的人
    @Select("<script> " +
            " select id from user " +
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
    List<Long> selectExistByIds(@Param("items") List<Long> ids);


    @Select("<script> " +
            " select * from user " +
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
    List<UserDO> batchSelectByIds(@Param("items") List<Long> ids);
}
