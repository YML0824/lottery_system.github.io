package com.yml.lotterysystem.service.dto;

import com.yml.lotterysystem.dao.dataobject.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * User: YY_ang
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PrizeDTO extends BaseDO {
    // 奖品ID
    private Long prizeId;
    // 奖品名称
    private String name;
    // 奖品描述
    private String description;
    // 奖品价格
    private BigDecimal price;

    // 奖品图片URL
    private String imageUrl;
}
