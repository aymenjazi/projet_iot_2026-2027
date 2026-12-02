package org.sem31.projet_iot.entites;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection="chambre")
public class chambreMongo {
	@Id
	private Integer id;
	private String nom_chambre;
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getNom_chambre() {
		return nom_chambre;
	}
	public void setNom_chambre(String nom_chambre) {
		this.nom_chambre = nom_chambre;
	}
	
}
