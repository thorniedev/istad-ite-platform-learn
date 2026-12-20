package kh.edu.istad.platform.order.persistence.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@Configuration
@EnableR2dbcRepositories(basePackages = "kh.edu.istad.platform.order.persistence.repository")
public class OrderPersistenceConfig {
}

