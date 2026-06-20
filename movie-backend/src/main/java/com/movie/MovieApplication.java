package com.movie;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 电影资讯和购票系统启动类
 */
@SpringBootApplication
@MapperScan("com.movie.mapper")
@EnableScheduling
public class MovieApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
        System.out.println("========================================");
        System.out.println("电影资讯和购票系统启动成功！");
        System.out.println("接口文档地址: http://localhost:8080/api");
        System.out.println("========================================");
    }
}
