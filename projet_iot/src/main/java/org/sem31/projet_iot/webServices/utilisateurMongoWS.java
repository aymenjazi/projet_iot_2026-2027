package org.sem31.projet_iot.webServices;

import java.util.List;

import org.sem31.projet_iot.entites.utilisateurMongo;
import org.sem31.projet_iot.entites.utilisateurSQL;
import org.sem31.projet_iot.repository.utilisateurMongoRepository;
import org.sem31.projet_iot.repository.utilisateurSQLRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
@Service
public class utilisateurMongoWS {
	@Autowired
	utilisateurMongoRepository uMrep;
	@Autowired
	utilisateurSQLRepository uSrep;
	@Scheduled(fixedDelay = 30000)
	public void synchroniser() {
		List<utilisateurSQL> liste=uSrep.findAll();
		try{
			for (utilisateurSQL user:liste) {
				utilisateurMongo ch=new utilisateurMongo();;
				ch.setId(user.getId());
				ch.setNom(user.getNom());
				ch.setPrenom(user.getPrenom());
				ch.setEmail(user.getEmail());
				ch.setPassword(user.getPassword());
				ch.setPhone(user.getPhone());
				utilisateurMongo saved=uMrep.save(ch);
				if(saved!=null)
					System.out.println("utilisateur is saved...");
			}
			
		}
		catch(Exception e) {
			System.out.println("erreur de connexion avec la base de données mongo db cloud "+ e.getMessage());
		}
		
	}

}
