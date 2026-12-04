package com.example.food2luck.upload;

import com.example.food2luck.common.web.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Stores images (menus, trucks, business licences) on local disk and serves them under /uploads. */
@RestController
public class UploadController {

    private static final Set<String> IMAGE_TYPES = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path dir;

    public UploadController(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.dir = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
    }

    @PostMapping("/uploads")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@RequestParam("file") MultipartFile file,
                                      Authentication authentication,
                                      HttpServletRequest request) throws IOException {
        CurrentUser.id(authentication);
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!IMAGE_TYPES.contains(ext)) {
            throw new IllegalArgumentException("이미지 파일(png, jpg, gif, webp)만 올릴 수 있어요.");
        }
        String stored = UUID.randomUUID() + "." + ext;
        file.transferTo(dir.resolve(stored));
        String url = ServletUriComponentsBuilder.fromContextPath(request).path("/uploads/").path(stored).toUriString();
        return Map.of("url", url);
    }
}
