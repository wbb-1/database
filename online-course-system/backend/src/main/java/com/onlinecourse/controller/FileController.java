package com.onlinecourse.controller;

import com.onlinecourse.common.Result;
import com.onlinecourse.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件上传")
@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileService fileService;

    @Operation(summary = "上传图片")
    @PostMapping("/upload/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.uploadFile(file, "images");
            return Result.success(url);
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "上传视频")
    @PostMapping("/upload/video")
    public Result<String> uploadVideo(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.uploadFile(file, "videos");
            return Result.success(url);
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "上传文档")
    @PostMapping("/upload/document")
    public Result<String> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.uploadFile(file, "documents");
            return Result.success(url);
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "通用文件上传")
    @PostMapping("/upload")
    public Result<Object> upload(@RequestParam("file") MultipartFile file) {
        try {
            String contentType = file.getContentType();
            String folder = "others";
            
            if (contentType != null) {
                if (contentType.startsWith("image/")) {
                    folder = "images";
                } else if (contentType.startsWith("video/")) {
                    folder = "videos";
                } else if (contentType.contains("pdf") || contentType.contains("document") || 
                          contentType.contains("powerpoint") || contentType.contains("presentation")) {
                    folder = "documents";
                }
            }
            
            String url = fileService.uploadFile(file, folder);
            return Result.success(new FileUploadResult(url, file.getOriginalFilename(), file.getSize()));
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
    
    public static class FileUploadResult {
        private String url;
        private String filename;
        private Long size;
        
        public FileUploadResult(String url, String filename, Long size) {
            this.url = url;
            this.filename = filename;
            this.size = size;
        }
        
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getFilename() { return filename; }
        public void setFilename(String filename) { this.filename = filename; }
        public Long getSize() { return size; }
        public void setSize(Long size) { this.size = size; }
    }
}
