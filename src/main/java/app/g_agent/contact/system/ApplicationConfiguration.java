package app.g_agent.contact.system;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableTransactionManagement
public class ApplicationConfiguration {
    // @Bean
    //  @LoadBalanced 
    // public RestTemplate restTemplate() {
    //     return new RestTemplate();
    // }
}
