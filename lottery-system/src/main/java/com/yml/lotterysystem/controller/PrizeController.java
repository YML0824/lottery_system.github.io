package com.yml.lotterysystem.controller;

import com.yml.lotterysystem.common.errorcode.ControllerErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ControllerException;
import com.yml.lotterysystem.common.pojo.CommonResult;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import com.yml.lotterysystem.controller.param.CreatePrizeParam;
import com.yml.lotterysystem.controller.param.PageParam;
import com.yml.lotterysystem.controller.result.FindPrizeListResult;
import com.yml.lotterysystem.service.PictureService;
import com.yml.lotterysystem.service.PrizeService;
import com.yml.lotterysystem.service.dto.PageListDTO;
import com.yml.lotterysystem.service.dto.PrizeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.stream.Collectors;

/**
 * User: YY_ang
 */
@Slf4j
@RestController
public class PrizeController {

//    private final static Logger logger = LoggerFactory.getLogger(PrizeController.class);

    @Autowired
    private PictureService pictureService;

    @Autowired
    private PrizeService prizeService;

    @RequestMapping("/pic/upload")
    public String uploadPicture(@RequestParam("file") MultipartFile multipartFile) {
        return pictureService.savePicture(multipartFile);
    }

    //创建奖品
    //这里使用的是表单数据进行提交的，所以使用RequestPart用于接收表单数据multipart/from-data
    @PostMapping("/prize/create")
    public CommonResult<Long> createPrize(@Validated @RequestPart("param") CreatePrizeParam param,
                                          @RequestPart("prizePic") MultipartFile prizePic) {
        log.info("createPrize  CreatePrizeParam：{}", JacksonUtil.writeValueAsString(param));
        return CommonResult.success(prizeService.createPrize(param, prizePic));
    }


    @GetMapping("/prize/find-list")
    public CommonResult<FindPrizeListResult> findPrizeList( PageParam param) {
        log.info("findPrizeList PageParam: {}", JacksonUtil.writeValueAsString(param));
        PageListDTO<PrizeDTO> pageListDTO = prizeService.findPrizeList(param);
        return CommonResult.success(ConvertToFindPrizeListResult(pageListDTO));
    }

    private FindPrizeListResult ConvertToFindPrizeListResult(PageListDTO<PrizeDTO> pageListDTO) {
        if (pageListDTO == null) {
            throw new ControllerException(ControllerErrorCodeConstants.FIND_PRIZE_LIST_ERROR);
        }
        FindPrizeListResult result = new FindPrizeListResult();
        result.setTotal(pageListDTO.getTotal());
        result.setRecords(pageListDTO.getRecords().stream()
                .map(prizeDTO -> {
                    FindPrizeListResult.PrizeInfo prizeInfo = new FindPrizeListResult.PrizeInfo();
                    prizeInfo.setPrizeId(prizeDTO.getPrizeId());
                    prizeInfo.setPrizeName(prizeDTO.getName());
                    prizeInfo.setDescription(prizeDTO.getDescription());
                    prizeInfo.setPrice(prizeDTO.getPrice());
                    prizeInfo.setImageUrl(prizeDTO.getImageUrl());
                    return prizeInfo;
                }).collect(Collectors.toList())
        );
        return result;
    }
}
