package com.sky.controller.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.sky.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import com.sky.utils.AliOssUtil;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {
  @Autowired
  private AliOssUtil aliOssUtil;
  // 文件上传
  @PostMapping("/upload")
  @ApiOperation("文件上传")
  public Result<String> upload(MultipartFile file) {
    log.info("文件上传：{}", file);
    
    try {
      String originalFileName = file.getOriginalFilename();
      String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
      String newFileName = UUID.randomUUID().toString() + extension;
      String filePath = aliOssUtil.upload(file.getBytes(), newFileName);
      return Result.success(filePath);
    } catch (IOException e) {
      log.error("文件上传失败：{}", e);
      
    }
    return Result.success("文件上传成功");
  }
}
