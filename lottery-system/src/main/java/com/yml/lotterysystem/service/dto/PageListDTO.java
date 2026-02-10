package com.yml.lotterysystem.service.dto;

import lombok.Data;

import java.util.List;

/**
 * User: YY_ang
 */
@Data
public class PageListDTO<T> {
    // 总数量
    private Integer total;
    // 列表数据
    private List<T> records;

    public PageListDTO(Integer total, List<T> records) {
        this.total = total;
        this.records = records;
    }
}
