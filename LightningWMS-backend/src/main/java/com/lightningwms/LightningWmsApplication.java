package com.lightningwms;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan(basePackages = "com.lightningwms.modules", markerInterface = BaseMapper.class)
@EnableScheduling
public class LightningWmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LightningWmsApplication.class, args);
    }
}
