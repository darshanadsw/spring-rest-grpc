package com.example.config;

import com.example.api.v2.ItemsV2ApiController;
import com.example.api.v2.ItemsV2ApiDelegate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers OpenAPI-generated v1 and v2 controllers with explicit bean names
 * so both can coexist (same simple class name in different packages).
 */
@Configuration
public class ApiV2ControllerConfig {

    @Bean(name = "itemsApiController")
    public com.example.api.v1.ItemsApiController itemsApiController(
            com.example.api.v1.ItemsApiDelegate itemsApiDelegateImpl) {
        return new com.example.api.v1.ItemsApiController(itemsApiDelegateImpl);
    }

    @Bean(name = "itemsApiV2Controller")
    public ItemsV2ApiController itemsApiV2Controller(ItemsV2ApiDelegate delegate) {
        return new ItemsV2ApiController(delegate);
    }
}
