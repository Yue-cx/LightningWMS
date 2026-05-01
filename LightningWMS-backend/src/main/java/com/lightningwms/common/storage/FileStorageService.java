package com.lightningwms.common.storage;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.lightningwms.common.enums.ResponseCode;
import com.lightningwms.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final StorageProperties properties;

    public FileStorageService(StorageProperties properties) {
        this.properties = properties;
    }

    public UploadResult uploadAvatar(MultipartFile file, String extension) {
        String filename = UUID.randomUUID() + "." + extension;
        if ("oss".equalsIgnoreCase(normalize(properties.getType()))) {
            return uploadToOss(file, filename, resolveOssAvatarDir(), "OSS头像上传失败，请检查OSS配置或网络连接");
        }
        return uploadToLocal(file, filename, resolveLocalAvatarDir(), "头像上传失败，请稍后重试");
    }

    public UploadResult uploadProductImage(MultipartFile file, String extension) {
        String filename = UUID.randomUUID() + "." + extension;
        if ("oss".equalsIgnoreCase(normalize(properties.getType()))) {
            return uploadToOss(file, filename, resolveOssProductImageDir(), "OSS商品图片上传失败，请检查OSS配置或网络连接");
        }
        return uploadToLocal(file, filename, resolveLocalProductImageDir(), "商品图片上传失败，请稍后重试");
    }

    private UploadResult uploadToLocal(MultipartFile file, String filename, String dir, String errorMessage) {
        StorageProperties.Local local = properties.getLocal() == null ? new StorageProperties.Local() : properties.getLocal();
        Path root = Paths.get(defaultText(local.getPath(), "uploads")).toAbsolutePath().normalize();
        String objectKey = joinPath(dir, filename);
        Path target = root.resolve(objectKey).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST.getCode(), "非法文件路径");
        }
        try {
            Files.createDirectories(target.getParent());
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            }
            String url = joinUrl(defaultText(local.getUrlPrefix(), "/uploads"), objectKey);
            return new UploadResult(objectKey, url);
        } catch (IOException ex) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR.getCode(), errorMessage);
        }
    }

    private UploadResult uploadToOss(MultipartFile file, String filename, String dir, String errorMessage) {
        StorageProperties.Oss oss = properties.getOss();
        validateOssConfig(oss);

        String objectKey = joinPath(dir, filename);
        OSS ossClient = buildOssClient(oss);
        try (InputStream inputStream = file.getInputStream()) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            if (StringUtils.hasText(file.getContentType())) {
                metadata.setContentType(file.getContentType());
            }
            ossClient.putObject(new PutObjectRequest(oss.getBucket().trim(), objectKey, inputStream, metadata));
            if (oss.isObjectAclPublicRead()) {
                ossClient.setObjectAcl(oss.getBucket().trim(), objectKey, CannedAccessControlList.PublicRead);
            }
            return new UploadResult(objectKey, buildOssPublicUrl(oss, objectKey));
        } catch (IOException | OSSException | ClientException ex) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR.getCode(), errorMessage);
        } finally {
            ossClient.shutdown();
        }
    }

    private OSS buildOssClient(StorageProperties.Oss oss) {
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        DefaultCredentialProvider provider = new DefaultCredentialProvider(
            oss.getAccessKeyId().trim(),
            oss.getAccessKeySecret().trim()
        );
        return OSSClientBuilder.create()
            .credentialsProvider(provider)
            .clientConfiguration(clientBuilderConfiguration)
            .region(oss.getRegion().trim())
            .endpoint(oss.getEndpoint().trim())
            .build();
    }

    private void validateOssConfig(StorageProperties.Oss oss) {
        if (oss == null) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR.getCode(), "OSS配置未初始化");
        }
        requireText(oss.getEndpoint(), "OSS_ENDPOINT 未配置");
        requireText(oss.getRegion(), "OSS_REGION 未配置");
        requireText(oss.getBucket(), "OSS_BUCKET 未配置");
        requireText(oss.getAccessKeyId(), "OSS_ACCESS_KEY_ID 未配置");
        requireText(oss.getAccessKeySecret(), "OSS_ACCESS_KEY_SECRET 未配置");
    }

    private String buildOssPublicUrl(StorageProperties.Oss oss, String objectKey) {
        String publicBaseUrl = normalize(oss.getPublicBaseUrl());
        if (!StringUtils.hasText(publicBaseUrl)) {
            String endpoint = normalize(oss.getEndpoint()).replaceFirst("^https?://", "");
            publicBaseUrl = "https://" + oss.getBucket().trim() + "." + endpoint;
        }
        return joinUrl(publicBaseUrl, objectKey);
    }

    private void requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR.getCode(), message);
        }
    }

    private String joinPath(String prefix, String filename) {
        String cleanPrefix = defaultText(prefix, "").replace("\\", "/").replaceAll("^/+", "").replaceAll("/+$", "");
        String cleanFilename = filename.replace("\\", "/").replaceAll("^/+", "");
        return StringUtils.hasText(cleanPrefix) ? cleanPrefix + "/" + cleanFilename : cleanFilename;
    }

    private String joinUrl(String baseUrl, String objectKey) {
        String cleanBaseUrl = defaultText(baseUrl, "").replaceAll("/+$", "");
        String cleanObjectKey = objectKey.replace("\\", "/").replaceAll("^/+", "");
        return cleanBaseUrl + "/" + cleanObjectKey;
    }

    private String resolveLocalAvatarDir() {
        StorageProperties.Local local = properties.getLocal() == null ? new StorageProperties.Local() : properties.getLocal();
        return defaultText(local.getAvatarDir(), "avatars");
    }

    private String resolveLocalProductImageDir() {
        StorageProperties.Local local = properties.getLocal() == null ? new StorageProperties.Local() : properties.getLocal();
        return defaultText(local.getProductImageDir(), "product-images");
    }

    private String resolveOssAvatarDir() {
        StorageProperties.Oss oss = properties.getOss() == null ? new StorageProperties.Oss() : properties.getOss();
        return defaultText(oss.getAvatarDir(), "avatars");
    }

    private String resolveOssProductImageDir() {
        StorageProperties.Oss oss = properties.getOss() == null ? new StorageProperties.Oss() : properties.getOss();
        return defaultText(oss.getProductImageDir(), "product-images");
    }

    private String defaultText(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
