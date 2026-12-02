package org.sem31.projet_iot.entites;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="chambre")
public class chambreSQL {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int id;
	@Column(name="nom_chambre",nullable=false,length=20)
	private String nom_chambre;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNom_chambre() {
		return nom_chambre;
	}
	public void setNom_chambre(String nom_chambre) {
		this.nom_chambre = nom_chambre;
	}	
}
