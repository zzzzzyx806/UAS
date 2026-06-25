package com.uas.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * UAS 应用启动类
 */
@SpringBootApplication(scanBasePackages = "com.uas")
@MapperScan("com.uas.**.mapper")
public class UasApplication {

    public static void main(String[] args) {
        SpringApplication.run(UasApplication.class, args);
        System.out.println("UAS 应用启动成功！");
    }
}