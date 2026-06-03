package com.gold.goldinventory;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 扫描Mapper接口（必须加）
@MapperScan("com.gold.goldinventory.mapper")
@SpringBootApplication
public class GoldInventoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(GoldInventoryApplication.class, args);
    }
}