package com.zpfw.top.basic;

import com.zpfw.top.common.feign.annotation.EnableTopFeignClients;
import com.zpfw.top.common.security.annotation.EnableTopResourceServer;
import com.zpfw.top.common.swagger.annotation.EnableTopDoc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
* @author pig archetype
* <p>
* 项目启动类
*/
@EnableTopDoc(value = "basic")
@EnableTopFeignClients
@EnableTopResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class TopBasicApplication {

    public static void main(String[] args) {
        SpringApplication.run(TopBasicApplication.class, args);
    }

}
