package com.yml.lotterysystem.dao.dataobject;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * User: YY_ang
 */
@Data
public class BaseDO implements Serializable {
    //主键
    private Long id;

    //创建时间
    private Date gmtCreate;

    //修改时间
    private Date gmtModified;
}
