package com.bidforsure.tools;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import com.bidforsure.tools.whatsapp.WhatsAppProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@EnableAsync   // Enables @Async on WhatsAppService.sendOtp()
@EnableRetry   // Enables @Retryable on WhatsAppService.sendOtp()
@EnableScheduling // Enables @Scheduled methods for periodic lead-supplier matching
@EnableCaching
public class ToolsApplication extends SpringBootServletInitializer {
	public static void main(String[] args) {
		SpringApplication.run(ToolsApplication.class, args);
	}
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
		// TODO Auto-generated method stub
		return builder.sources(ToolsApplication.class);
	}
	@Bean
	ModelMapper modelMapper() {
		return new ModelMapper();
	}
	@Bean
	WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**").allowedOrigins("*");
			}
		};
	}
	@Bean
	public WebMvcConfigurer customConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
				configurer.defaultContentType(MediaType.APPLICATION_JSON);
			}
		};
	}
    /**
     * Single shared WebClient instance for all WhatsApp API calls.
     * - Base URL set once (no repetition per call)
     * - Auth header set once (no repetition per call)
     * - Connection pooled internally by Reactor Netty
     * - 1MB codec buffer (safe for Meta API responses)
     */
    @Bean
    public WebClient whatsAppWebClient(WhatsAppProperties props) {
        return WebClient.builder()
            .baseUrl(props.getApiUrl())
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + props.getAccessToken())
            .codecs(configurer -> configurer
                .defaultCodecs()
                .maxInMemorySize(1024 * 1024)) // 1MB
            .build();
    }
}
