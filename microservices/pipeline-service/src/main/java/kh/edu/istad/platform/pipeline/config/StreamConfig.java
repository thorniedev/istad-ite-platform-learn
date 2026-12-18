package kh.edu.istad.platform.pipeline.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class StreamConfig {


    // Consumer :

    @Bean
    public Consumer<Product> productConsumer(){
        return product -> System.out.println("Product: " + product);
    }

}
