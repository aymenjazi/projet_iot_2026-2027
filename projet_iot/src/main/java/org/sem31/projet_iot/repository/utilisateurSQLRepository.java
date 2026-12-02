package org.sem31.projet_iot.repository;

import org.sem31.projet_iot.entites.utilisateurSQL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface utilisateurSQLRepository extends JpaRepository<utilisateurSQL,Integer> {
	utilisateurSQL findByEmailAndPassword(String email,String password);
	

}
