package org.sem31.projet_iot.repository;

import org.sem31.projet_iot.entites.manipulation_chambre_mongo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface manipulation_chambre_mongo_repository extends MongoRepository<manipulation_chambre_mongo,Integer>{

}
