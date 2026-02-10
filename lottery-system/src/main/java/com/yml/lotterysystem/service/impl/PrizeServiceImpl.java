package com.yml.lotterysystem.service.impl;

import com.yml.lotterysystem.controller.param.CreatePrizeParam;
import com.yml.lotterysystem.controller.param.PageParam;
import com.yml.lotterysystem.controller.result.FindPrizeListResult;
import com.yml.lotterysystem.dao.dataobject.PrizeDO;
import com.yml.lotterysystem.dao.mapper.PrizeMapper;
import com.yml.lotterysystem.service.PrizeService;
import com.yml.lotterysystem.service.dto.PageListDTO;
import com.yml.lotterysystem.service.dto.PrizeDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * User: YY_ang
 */
@Service
public class PrizeServiceImpl implements PrizeService {
    @Autowired
    private PictureServiceImpl pictureService;

    @Autowired
    private PrizeMapper prizeMapper;

    @Override
    public Long createPrize(CreatePrizeParam param, MultipartFile prizePic) {
        //上传图片
        String fileName = pictureService.savePicture(prizePic);

        //存库
        PrizeDO prizeDO = new PrizeDO();
        prizeDO.setName(param.getPrizeName());
        prizeDO.setDescription(param.getDescription());
        prizeDO.setPrice(param.getPrice());
        prizeDO.setImageUrl(fileName);

        prizeMapper.insertPrize(prizeDO);
        return prizeDO.getId();
    }

    @Override
    public PageListDTO<PrizeDTO> findPrizeList(PageParam param) {
        //总量
        int total = prizeMapper.count();

        //查询当前页列表
        List<PrizeDTO> prizeDTOList = new ArrayList<>();
        List<PrizeDO> prizeDOList = prizeMapper.selectPrizeList(param.getOffset(), param.getPageSize());
        for (PrizeDO prizeDO : prizeDOList) {

            PrizeDTO prizeDTO = new PrizeDTO();

            prizeDTO.setPrizeId(prizeDO.getId());
            prizeDTO.setName(prizeDO.getName());
            prizeDTO.setDescription(prizeDO.getDescription());
            prizeDTO.setPrice(prizeDO.getPrice());
            prizeDTO.setImageUrl(prizeDO.getImageUrl());

            prizeDTOList.add(prizeDTO);
        }
        return new PageListDTO<>(total, prizeDTOList);
    }


}
