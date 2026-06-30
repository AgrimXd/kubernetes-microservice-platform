package com.platform.orderservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "services")
public class ServiceUrlsConfig {

    private String userServiceUrl;
    private String productServiceUrl;
    private String notificationServiceUrl;

    public String getUserServiceUrl() { return userServiceUrl; }
    public void setUserServiceUrl(String userServiceUrl) { this.userServiceUrl = userServiceUrl; }
    public String getProductServiceUrl() { return productServiceUrl; }
    public void setProductServiceUrl(String productServiceUrl) { this.productServiceUrl = productServiceUrl; }
    public String getNotificationServiceUrl() { return notificationServiceUrl; }
    public void setNotificationServiceUrl(String notificationServiceUrl) { this.notificationServiceUrl = notificationServiceUrl; }
}
