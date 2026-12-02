package org.sem31.projet_iot.entites;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

public class manipulation_chambre_mongo {
	@Id
	private int id;
	/*@DocumentReference
	private utilisateurMongo user;*/
	@DocumentReference
	private chambreMongo chambre;
	private boolean Ec_Auto;
	private boolean allumee;
	private LocalDateTime created_at;
	
	public LocalDateTime getCreated_at() {
		return created_at;
	}
	public void setCreated_at(LocalDateTime created_at) {
		this.created_at = created_at;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	/*public utilisateurMongo getUser() {
		return user;
	}
	public void setUser(utilisateurMongo user) {
		this.user = user;
	}*/
	public chambreMongo getChambre() {
		return chambre;
	}
	public void setChambre(chambreMongo chambre) {
		this.chambre = chambre;
	}
	public boolean isEc_Auto() {
		return Ec_Auto;
	}
	public void setEc_Auto(boolean ec_Auto) {
		Ec_Auto = ec_Auto;
	}
	public boolean isAllumee() {
		return allumee;
	}
	public void setAllumee(boolean allumee) {
		this.allumee = allumee;
	}
	

}
