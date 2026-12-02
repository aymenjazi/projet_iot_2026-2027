package org.sem31.projet_iot.configuration;

import org.glassfish.jersey.server.ResourceConfig;
import org.sem31.projet_iot.webServices.chambreWS;
import org.sem31.projet_iot.webServices.manipulation_chambre_sql_WS;
import org.sem31.projet_iot.webServices.utilisateurWS;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class configJersey {
	@Bean
	public ResourceConfig ressourceConfig() {
		ResourceConfig config= new ResourceConfig();
		config.register(utilisateurWS.class);
		config.register(chambreWS.class);
		config.register(manipulation_chambre_sql_WS.class);
		return config;
		
	}
	

}
