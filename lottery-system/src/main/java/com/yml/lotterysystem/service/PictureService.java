package com.yml.lotterysystem.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * User: YY_ang
 */
public interface PictureService {

    //保存图片，图片也是文件，那么可以使用MultipartFile,这个是Spring提供的工具类
    //String 索引：上传后的文件名（唯一）
    String savePicture(MultipartFile multipartFile);
}
