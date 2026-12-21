package com.sportsmatch.api.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.type.LogicalType;

@Configuration(proxyBeanMethods = false)
public class JacksonConfig {

    @Bean
    public JsonMapperBuilderCustomizer strictJsonCustomizer() {
        return builder -> builder
                .withCoercionConfig(
                        LogicalType.Integer,
                        config -> config.setCoercion(
                                CoercionInputShape.String,
                                CoercionAction.Fail
                        )
                )
                .withCoercionConfig(
                        LogicalType.Float,
                        config -> config.setCoercion(
                                CoercionInputShape.String,
                                CoercionAction.Fail
                        )
                )
                .withCoercionConfig(
                        LogicalType.Textual,
                        config -> config
                                .setCoercion(
                                        CoercionInputShape.Integer,
                                        CoercionAction.Fail
                                )
                                .setCoercion(
                                        CoercionInputShape.Float,
                                        CoercionAction.Fail
                                )
                                .setCoercion(
                                        CoercionInputShape.Boolean,
                                        CoercionAction.Fail
                                )
                );
    }
}