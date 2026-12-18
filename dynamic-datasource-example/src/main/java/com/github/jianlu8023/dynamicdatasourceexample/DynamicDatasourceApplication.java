package com.github.jianlu8023.dynamicdatasourceexample;

import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.transaction.annotation.*;

@SpringBootApplication
@EnableTransactionManagement
public class DynamicDatasourceApplication {

    static {
        // 设置property 关闭 pagehelper 的banner
        System.setProperty("pagehelper.banner","false");
    }

    public static void main(String[] args) {
        SpringApplication.run(DynamicDatasourceApplication.class, args);
    }
}
