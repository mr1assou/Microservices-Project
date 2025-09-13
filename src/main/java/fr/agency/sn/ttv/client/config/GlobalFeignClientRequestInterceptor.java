package fr.norsys.sinaf.ttv.client.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GlobalFeignClientRequestInterceptor implements RequestInterceptor {
    @Value("${api.token}")
    private String apiToken;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("X-API-TOKEN", apiToken);
    }
}
