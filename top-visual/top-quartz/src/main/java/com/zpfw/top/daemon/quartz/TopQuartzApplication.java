package com.zpfw.top.daemon.quartz;

import com.zpfw.top.common.feign.annotation.EnableTopFeignClients;
import com.zpfw.top.common.security.annotation.EnableTopResourceServer;
import com.zpfw.top.common.swagger.annotation.EnableTopDoc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author frwcloud
 * @date 2023-07-05
 */
@EnableTopDoc("job")
@EnableTopFeignClients
@EnableTopResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class TopQuartzApplication {

	public static void main(String[] args) {
		SpringApplication.run(TopQuartzApplication.class, args);
	}

}
