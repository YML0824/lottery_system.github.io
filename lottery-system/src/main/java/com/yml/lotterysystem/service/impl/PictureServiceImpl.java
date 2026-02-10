package com.yml.lotterysystem.service.impl;

import com.yml.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ServiceException;
import com.yml.lotterysystem.service.PictureService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * User: YY_ang
 */
@Component
public class PictureServiceImpl implements PictureService {

    @Value("${pic.local-path}")
    private String localPath;

    //实现保存图片的服务
    @Override
    public String savePicture(MultipartFile multipartFile) {
        //创建目录，保存图片
        File dir = new File(localPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        //创建索引
        //aaa.jpg ->xxx.jpg
        //aaa.jpg  .jpg xxx    xxx.jpg
        String  filename=  multipartFile.getOriginalFilename();
        assert filename != null;
        //获取文件后缀
        String suffix = filename.substring(filename.lastIndexOf("."));
        filename = UUID.randomUUID()+suffix;

        //图片保存
        try {
            multipartFile.transferTo(new File(localPath+"/"+filename));
        } catch (IOException e) {
            throw new ServiceException(ServiceErrorCodeConstants.PICTURE_UPLOAD_ERROR);
        }

        return filename;
    }
}
