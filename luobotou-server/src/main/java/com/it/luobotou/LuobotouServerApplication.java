package com.it.luobotou;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@MapperScan("com.it.luobotou.mapper")
@EnableCaching
public class LuobotouServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LuobotouServerApplication.class, args);
    }

}
