package org.sem31.projet_iot.webServices;

import java.util.List;

import org.sem31.projet_iot.entites.chambreMongo;
import org.sem31.projet_iot.entites.chambreSQL;
import org.sem31.projet_iot.repository.chambreMongoRepository;
import org.sem31.projet_iot.repository.chambreSQLRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
@Service
public class chambreMongoWS {
	@Autowired
	chambreMongoRepository chMrep;
	@Autowired
	chambreSQLRepository chSrep;
	@Scheduled(fixedDelay = 30000)
	public void synchroniser() {
		List<chambreSQL> liste=chSrep.findAll();
		try{
			for (chambreSQL chambre:liste) {
				chambreMongo ch=new chambreMongo();
				ch.setId(chambre.getId());
				ch.setNom_chambre(chambre.getNom_chambre());
				chambreMongo saved=chMrep.save(ch);
				if(saved!=null)
					System.out.println("chamber is saved");
			}
		}
		catch(Exception e) {
			System.out.println("erreur de connexion avec la base de données mongo db cloud "+ e.getMessage());
		}
		
		
	}
}
