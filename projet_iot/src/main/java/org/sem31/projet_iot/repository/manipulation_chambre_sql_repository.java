package org.sem31.projet_iot.repository;

import org.sem31.projet_iot.entites.manipulation_chambre_SQL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface manipulation_chambre_sql_repository extends JpaRepository<manipulation_chambre_SQL,Integer>{
	manipulation_chambre_SQL findTopByChambreIdOrderByCreatedAtDesc(int chambre_id);

}
