package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${app.upload.base-dir:${user.dir}/uploads}")
    private String baseDir;

    @Value("${app.upload.public-path:/img}")
    private String publicPath;

    @PostMapping("/avatar")
    public ResponseEntity<Result<Map<String, String>>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "avatars");
    }

    @PostMapping("/logo")
    public ResponseEntity<Result<Map<String, String>>> uploadLogo(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "logos");
    }

    private ResponseEntity<Result<Map<String, String>>> handleUpload(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Result.error("File is required."));
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Result.error("Only image files are allowed."));
        }

        if (file.getSize() > 2 * 1024 * 1024) {
            return ResponseEntity.badRequest().body(Result.error("File size must be <= 2MB."));
        }

        String extension = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID().toString().replace("-", "") + extension;

        Path targetDir = Paths.get(baseDir, "img", folder);
        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(filename);
            file.transferTo(targetFile.toFile());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Result.error("Upload failed."));
        }

        String url = publicPath + "/" + folder + "/" + filename;
        Map<String, String> data = new HashMap<>();
        data.put("url", url);
        return ResponseEntity.ok(Result.success(data));
    }

    private String getExtension(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "";
        }
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        return filename.substring(index);
    }
}
