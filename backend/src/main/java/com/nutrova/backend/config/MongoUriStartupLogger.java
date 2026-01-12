package com.nutrova.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class MongoUriStartupLogger {
	private static final Logger log = LoggerFactory.getLogger(MongoUriStartupLogger.class);

	@Bean
	ApplicationRunner mongoUriLogRunner(Environment environment) {
		return args -> {
			String uri = environment.getProperty("spring.data.mongodb.uri");
			if (uri == null || uri.isBlank()) {
				log.warn("MongoDB URI is not configured (spring.data.mongodb.uri is blank)");
				return;
			}

			log.info("MongoDB URI (redacted): {}", redactMongoUri(uri));
		};
	}

	static String redactMongoUri(String uri) {
		// Redact password in common URI forms:
		// mongodb+srv://user:pass@host/db  -> mongodb+srv://user:***@host/db
		return uri.replaceAll("(?i)(mongodb(\\+srv)?://[^:/@]+:)([^@]+)(@)", "$1***$4");
	}
}
