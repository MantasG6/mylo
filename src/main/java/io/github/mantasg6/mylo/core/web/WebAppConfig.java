package io.github.mantasg6.mylo.core.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves the web app's only page for each of its routes, so that a route can be reloaded or opened directly.
 * Every screen in {@code mobile/app} with its own path needs an entry here. Other unknown paths stay 404.
 *
 */
@Configuration
public class WebAppConfig implements WebMvcConfigurer {

    private static final String PAGE = "forward:/index.html";

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/goals").setViewName(PAGE);
        registry.addViewController("/w/{id}").setViewName(PAGE);
    }
}
