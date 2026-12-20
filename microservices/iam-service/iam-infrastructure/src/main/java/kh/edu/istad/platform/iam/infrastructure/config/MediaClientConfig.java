package kh.edu.istad.platform.iam.infrastructure.config;

import kh.edu.istad.platform.iam.infrastructure.client.MediaServiceClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class MediaClientConfig {

    @Value("${media.service.url:http://localhost:8086}")
    private String mediaServiceUrl;

    @Bean
    public MediaServiceClient mediaServiceClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl(mediaServiceUrl)
                .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(MediaServiceClient.class);
    }
}