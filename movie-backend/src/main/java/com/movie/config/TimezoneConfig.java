package com.movie.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

/**
 * 与 JDBC（serverTimezone=Asia/Shanghai）、Jackson（GMT+8）对齐，避免服务器默认时区为 UTC 时
 * 「放映时间」与 LocalDateTime.now() 比较出现误判（例如场次已排到次日仍提示已过期）。
 */
@Configuration
public class TimezoneConfig {

    @PostConstruct
    public void setDefaultTimezone() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
    }
}
