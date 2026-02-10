package com.yml.lotterysystem.dao.dataobject;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * User: YY_ang
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PrizeDO extends BaseDO {
    //奖品名称
    private String name;
    //奖品描述
    private String description;
    //奖品价格
    private BigDecimal price;
    //奖品图片
    private String imageUrl;


}
