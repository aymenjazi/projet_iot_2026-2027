package org.sem31.projet_iot.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class securityConfig {
	@Bean
	public PasswordEncoder passwordEncrypt(){
		return new BCryptPasswordEncoder();
	}
}
