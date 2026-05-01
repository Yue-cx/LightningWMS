package com.lightningwms.common.controller;

import com.lightningwms.common.enums.ResponseCode;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.storage.FileStorageService;
import com.lightningwms.common.storage.UploadResult;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final long MAX_AVATAR_SIZE = 2 * 1024 * 1024L;
    private static final Set<String> ALLOWED_AVATAR_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/avatars")
    public ApiResponse<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        validateImage(file, "头像");
        String extension = resolveExtension(file.getOriginalFilename());
        UploadResult result = fileStorageService.uploadAvatar(file, extension);
        return ApiResponse.success("头像上传成功", Map.of(
            "key", result.key(),
            "url", result.url()
        ));
    }

    @PostMapping("/product-images")
    public ApiResponse<Map<String, String>> uploadProductImage(@RequestParam("file") MultipartFile file) {
        validateImage(file, "商品图片");
        String extension = resolveExtension(file.getOriginalFilename());
        UploadResult result = fileStorageService.uploadProductImage(file, extension);
        return ApiResponse.success("商品图片上传成功", Map.of(
            "key", result.key(),
            "url", result.url()
        ));
    }

    private void validateImage(MultipartFile file, String label) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST.getCode(), "请选择" + label + "文件");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BusinessException(ResponseCode.BAD_REQUEST.getCode(), label + "大小不能超过2MB");
        }
        String extension = resolveExtension(file.getOriginalFilename());
        if (!ALLOWED_AVATAR_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST.getCode(), label + "仅支持 JPG、PNG、WEBP、GIF 格式");
        }
        String contentType = file.getContentType();
        if (StringUtils.hasText(contentType) && !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BusinessException(ResponseCode.BAD_REQUEST.getCode(), "请选择图片文件作为" + label);
        }
    }

    private String resolveExtension(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            throw new BusinessException(ResponseCode.BAD_REQUEST.getCode(), "图片文件格式不正确");
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
