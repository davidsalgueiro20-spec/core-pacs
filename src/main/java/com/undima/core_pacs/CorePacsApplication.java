package com.undima.core_pacs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.undima.core_pacs")
@EntityScan(basePackages = "com.undima.core_pacs.entity")
@EnableJpaRepositories(basePackages = "com.undima.core_pacs.repository")
@EnableAsync
@EnableAspectJAutoProxy(proxyTargetClass = true)
@EnableScheduling
public class CorePacsApplication {

	public static void main(String[] args) {
		SpringApplication.run(CorePacsApplication.class, args);
	}

}