package org.sem31.projet_iot.webServices;

import java.util.List;

import org.sem31.projet_iot.entites.chambreMongo;
import org.sem31.projet_iot.entites.manipulation_chambre_SQL;
import org.sem31.projet_iot.entites.manipulation_chambre_mongo;
import org.sem31.projet_iot.repository.manipulation_chambre_mongo_repository;
import org.sem31.projet_iot.repository.manipulation_chambre_sql_repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;

public class manipulation_chambre_mongoWS {
	@Autowired
	manipulation_chambre_mongo_repository manipchmongorepo;
	@Autowired
	manipulation_chambre_sql_repository manipchsqlrepo;
	@Scheduled(fixedDelay = 30000)
	public void synchroniser() {
		List<manipulation_chambre_SQL> liste=manipchsqlrepo.findAll();
		try{
			for (manipulation_chambre_SQL manip:liste) {
				manipulation_chambre_mongo ch=new manipulation_chambre_mongo();
				ch.setId(manip.getId());
				chambreMongo chmongo=new chambreMongo();
				chmongo.setId(manip.getChambre().getId());
				chmongo.setNom_chambre(manip.getChambre().getNom_chambre());
				ch.setChambre(chmongo);
				ch.setAllumee(manip.isAllumee());
				ch.setEc_Auto(manip.isEc_Auto());
				ch.setCreated_at(manip.getCreated_at());
				manipulation_chambre_mongo saved=manipchmongorepo.save(ch);
				if(saved!=null)
					System.out.println("manipulation is saved in mongo db...");
			}
			
		}
		catch(Exception e) {
			System.out.println("erreur de connexion avec la base de données mongo db cloud "+ e.getMessage());
		}
		
	}


}
