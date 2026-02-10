package com.yml.lotterysystem.service;

import com.yml.lotterysystem.controller.param.CreatePrizeParam;
import com.yml.lotterysystem.controller.param.PageParam;
import com.yml.lotterysystem.service.dto.PageListDTO;
import com.yml.lotterysystem.service.dto.PrizeDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * User: YY_ang
 */
@Service
public interface PrizeService {

    //创建单个奖品，返回值是奖品ID
    Long createPrize(CreatePrizeParam param,MultipartFile prizePic);

    //分页查询奖品列表
    PageListDTO<PrizeDTO> findPrizeList(PageParam param);
}
