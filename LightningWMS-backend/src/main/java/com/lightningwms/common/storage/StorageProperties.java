package com.lightningwms.common.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "lightning.storage")
public class StorageProperties {

    private String type = "local";
    private Local local = new Local();
    private Oss oss = new Oss();

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Local getLocal() {
        return local;
    }

    public void setLocal(Local local) {
        this.local = local;
    }

    public Oss getOss() {
        return oss;
    }

    public void setOss(Oss oss) {
        this.oss = oss;
    }

    public static class Local {
        private String path = "uploads";
        private String urlPrefix = "/uploads";
        private String avatarDir = "avatars";
        private String productImageDir = "product-images";

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public String getUrlPrefix() {
            return urlPrefix;
        }

        public void setUrlPrefix(String urlPrefix) {
            this.urlPrefix = urlPrefix;
        }

        public String getAvatarDir() {
            return avatarDir;
        }

        public void setAvatarDir(String avatarDir) {
            this.avatarDir = avatarDir;
        }

        public String getProductImageDir() {
            return productImageDir;
        }

        public void setProductImageDir(String productImageDir) {
            this.productImageDir = productImageDir;
        }
    }

    public static class Oss {
        private String endpoint;
        private String region;
        private String bucket;
        private String accessKeyId;
        private String accessKeySecret;
        private String publicBaseUrl;
        private String avatarDir = "avatars";
        private String productImageDir = "product-images";
        private boolean objectAclPublicRead;

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getBucket() {
            return bucket;
        }

        public void setBucket(String bucket) {
            this.bucket = bucket;
        }

        public String getAccessKeyId() {
            return accessKeyId;
        }

        public void setAccessKeyId(String accessKeyId) {
            this.accessKeyId = accessKeyId;
        }

        public String getAccessKeySecret() {
            return accessKeySecret;
        }

        public void setAccessKeySecret(String accessKeySecret) {
            this.accessKeySecret = accessKeySecret;
        }

        public String getPublicBaseUrl() {
            return publicBaseUrl;
        }

        public void setPublicBaseUrl(String publicBaseUrl) {
            this.publicBaseUrl = publicBaseUrl;
        }

        public String getAvatarDir() {
            return avatarDir;
        }

        public void setAvatarDir(String avatarDir) {
            this.avatarDir = avatarDir;
        }

        public String getProductImageDir() {
            return productImageDir;
        }

        public void setProductImageDir(String productImageDir) {
            this.productImageDir = productImageDir;
        }

        public boolean isObjectAclPublicRead() {
            return objectAclPublicRead;
        }

        public void setObjectAclPublicRead(boolean objectAclPublicRead) {
            this.objectAclPublicRead = objectAclPublicRead;
        }
    }
}
