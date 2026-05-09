package com.vaultfx.web;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
  @Override
  public void addViewControllers(ViewControllerRegistry registry) {
    List.of(
            "/",
            "/positions",
            "/trades",
            "/counterparties",
            "/notifications",
            "/rates",
            "/audit",
            "/reports",
            "/settings")
        .forEach(path -> registry.addViewController(path).setViewName("forward:/index.html"));
  }
}
