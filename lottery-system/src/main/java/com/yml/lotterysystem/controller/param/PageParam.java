package com.yml.lotterysystem.controller.param;

import lombok.Data;

import java.io.Serializable;

/**
 * User: YY_ang
 */
@Data
public class PageParam implements Serializable {
    //当前页,默认第一页
    private Integer currentPage = 1;
    //每页大小
    private Integer pageSize = 10;


    //计算偏移量
    public Integer getOffset() {
        return (currentPage - 1) * pageSize;
    }
}
