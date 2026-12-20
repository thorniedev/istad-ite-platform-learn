package kh.edu.istad.platform.media.persistence.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EntityScan(basePackages = "kh.edu.istad.platform.media.persistence.entity")
@EnableJpaRepositories(basePackages = "kh.edu.istad.platform.media.persistence.repository")
public class MediaPersistenceConfig {

}
