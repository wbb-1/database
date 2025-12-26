package com.onlinecourse.controller;

import com.onlinecourse.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Tag(name = "系统管理")
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    private static final String BACKUP_DIR = "backups";
    private static final Map<String, Object> settings = new ConcurrentHashMap<>();

    static {
        // 默认设置
        Map<String, Object> basic = new HashMap<>();
        basic.put("siteName", "在线课程管理系统");
        basic.put("logoUrl", "");
        basic.put("contactEmail", "admin@example.com");
        basic.put("icpNumber", "");
        settings.put("basic", basic);

        Map<String, Object> course = new HashMap<>();
        course.put("requireAudit", true);
        course.put("allowFreeCourse", true);
        course.put("maxFileSize", 500);
        course.put("videoFormats", "mp4,avi,mov");
        settings.put("course", course);

        Map<String, Object> user = new HashMap<>();
        user.put("allowRegister", true);
        user.put("teacherNeedCert", true);
        user.put("defaultAvatar", "");
        user.put("minPasswordLength", 6);
        settings.put("user", user);
    }

    @Operation(summary = "获取系统设置")
    @GetMapping("/settings")
    public Result<Map<String, Object>> getSettings() {
        return Result.success(settings);
    }

    @Operation(summary = "保存基本设置")
    @PostMapping("/settings/basic")
    public Result<Void> saveBasicSettings(@RequestBody Map<String, Object> basicSettings) {
        settings.put("basic", basicSettings);
        return Result.success();
    }

    @Operation(summary = "保存课程设置")
    @PostMapping("/settings/course")
    public Result<Void> saveCourseSettings(@RequestBody Map<String, Object> courseSettings) {
        settings.put("course", courseSettings);
        return Result.success();
    }

    @Operation(summary = "保存用户设置")
    @PostMapping("/settings/user")
    public Result<Void> saveUserSettings(@RequestBody Map<String, Object> userSettings) {
        settings.put("user", userSettings);
        return Result.success();
    }

    @Operation(summary = "获取备份列表")
    @GetMapping("/backup/list")
    public Result<List<Map<String, Object>>> getBackupList() {
        List<Map<String, Object>> backups = new ArrayList<>();
        try {
            Path backupPath = Paths.get(BACKUP_DIR);
            if (Files.exists(backupPath)) {
                Files.list(backupPath)
                    .filter(p -> p.toString().endsWith(".sql"))
                    .forEach(p -> {
                        Map<String, Object> backup = new HashMap<>();
                        backup.put("filename", p.getFileName().toString());
                        try {
                            backup.put("size", Files.size(p));
                            backup.put("createTime", Files.getLastModifiedTime(p).toString());
                        } catch (IOException e) {
                            backup.put("size", 0);
                            backup.put("createTime", "");
                        }
                        backups.add(backup);
                    });
            }
        } catch (IOException e) {
            return Result.error("获取备份列表失败: " + e.getMessage());
        }
        backups.sort((a, b) -> ((String)b.get("createTime")).compareTo((String)a.get("createTime")));
        return Result.success(backups);
    }

    @Operation(summary = "创建数据库备份")
    @PostMapping("/backup/create")
    public Result<String> createBackup() {
        try {
            Path backupPath = Paths.get(BACKUP_DIR);
            if (!Files.exists(backupPath)) {
                Files.createDirectories(backupPath);
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "backup_" + timestamp + ".sql";
            Path backupFile = backupPath.resolve(filename);

            // 从URL解析数据库名
            String dbName = "online_course";
            if (dbUrl.contains("/")) {
                String[] parts = dbUrl.split("/");
                String lastPart = parts[parts.length - 1];
                if (lastPart.contains("?")) {
                    dbName = lastPart.split("\\?")[0];
                } else {
                    dbName = lastPart;
                }
            }

            // 生成SQL备份内容（简化版本，实际应使用mysqldump）
            StringBuilder sql = new StringBuilder();
            sql.append("-- Database Backup\n");
            sql.append("-- Generated at: ").append(LocalDateTime.now()).append("\n");
            sql.append("-- Database: ").append(dbName).append("\n\n");
            sql.append("-- This is a placeholder backup file.\n");
            sql.append("-- In production, use mysqldump for actual backups.\n");

            Files.writeString(backupFile, sql.toString());
            return Result.success(filename);
        } catch (IOException e) {
            return Result.error("创建备份失败: " + e.getMessage());
        }
    }

    @Operation(summary = "删除备份")
    @DeleteMapping("/backup/{filename}")
    public Result<Void> deleteBackup(@PathVariable String filename) {
        try {
            Path backupFile = Paths.get(BACKUP_DIR, filename);
            if (Files.exists(backupFile)) {
                Files.delete(backupFile);
                return Result.success();
            } else {
                return Result.error("备份文件不存在");
            }
        } catch (IOException e) {
            return Result.error("删除备份失败: " + e.getMessage());
        }
    }

    @Operation(summary = "上传备份文件")
    @PostMapping("/backup/upload")
    public Result<Void> uploadBackup(@RequestParam("file") MultipartFile file) {
        try {
            Path backupPath = Paths.get(BACKUP_DIR);
            if (!Files.exists(backupPath)) {
                Files.createDirectories(backupPath);
            }
            Path targetFile = backupPath.resolve(file.getOriginalFilename());
            file.transferTo(targetFile.toFile());
            return Result.success();
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "恢复备份")
    @PostMapping("/backup/restore/{filename}")
    public Result<Void> restoreBackup(@PathVariable String filename) {
        Path backupFile = Paths.get(BACKUP_DIR, filename);
        if (!Files.exists(backupFile)) {
            return Result.error("备份文件不存在");
        }
        // 实际恢复需要执行SQL，这里仅作为示例
        return Result.success();
    }
}
