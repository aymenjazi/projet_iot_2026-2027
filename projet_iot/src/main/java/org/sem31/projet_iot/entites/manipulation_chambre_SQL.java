package org.sem31.projet_iot.entites;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name="manipulation_chambre")
public class manipulation_chambre_SQL {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int id;
	/*@ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private utilisateurSQL user;*/
    @ManyToOne
    @JoinColumn(name = "id_chambre", nullable = false)
    private chambreSQL chambre;
	@Column(name="Ec_Auto",nullable=false)
	private boolean Ec_Auto;
	@Column(name="allumee",nullable=false)
	private boolean allumee;
	@Column(name="created_at",nullable=false)
	private LocalDateTime createdAt;
	@PrePersist
	public void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getCreated_at() {
		return createdAt;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	/*public utilisateurSQL getUser() {
		return user;
	}
	public void setUser(utilisateurSQL user) {
		this.user = user;
	}*/
	public chambreSQL getChambre() {
		return chambre;
	}
	public void setChambre(chambreSQL chambre) {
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

