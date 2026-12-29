package com.workshop.ordenes.infrastructure.output.adapter.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Habilita @Scheduled, que usa el adapter OrderProjectorSchedulerAdapter.
 * Los beans y settings se mantienen en clases de configuracion dedicadas, no en la clase @SpringBootApplication.
 * (En un proyecto con servicios externos, aqui tambien viviria ApiClientConfiguration con el WebClient.)
 */
@Configuration
@EnableScheduling
public class SchedulingConfiguration {
}
