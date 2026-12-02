package org.sem31.projet_iot.repository;

import org.sem31.projet_iot.entites.chambreSQL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface chambreSQLRepository extends JpaRepository<chambreSQL,Integer> {


}
