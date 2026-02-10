package com.yml.lotterysystem.service.activitystatus.operator;

import com.yml.lotterysystem.service.dto.ConvertActivityStatusDTO;

/**
 * User: YY_ang
 */
public abstract class AbstractActivityOperator {

    //控制处理顺序
    public abstract Integer sequence();

    //是否需要转换
    public abstract Boolean needConvert(ConvertActivityStatusDTO convertActivityStatusDTO);

    //真正的转换方法
    public abstract Boolean convert(ConvertActivityStatusDTO convertActivityStatusDTO);
}
