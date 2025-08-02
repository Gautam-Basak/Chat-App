package com.javaminds.chatapp.websocket.config;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import jakarta.websocket.server.ServerEndpointConfig;

public class SpringConfigurator extends ServerEndpointConfig.Configurator implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public <T> T getEndpointInstance(Class<T> clazz) throws InstantiationException {
        return context.getAutowireCapableBeanFactory().createBean(clazz);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        context = applicationContext;
    }
}
