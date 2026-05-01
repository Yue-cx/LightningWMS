package com.lightningwms.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.lightningwms.common.context.LoginUserContextHolder;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AuditMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        Long currentUserId = currentUserId();
        strictInsertFill(metaObject, "createBy", Long.class, currentUserId);
        strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        strictInsertFill(metaObject, "updateBy", Long.class, currentUserId);
        strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        strictInsertFill(metaObject, "deleted", Integer.class, 0);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updateBy", Long.class, currentUserId());
        strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    private Long currentUserId() {
        return LoginUserContextHolder.get() == null ? 0L : LoginUserContextHolder.get().getUserId();
    }
}
