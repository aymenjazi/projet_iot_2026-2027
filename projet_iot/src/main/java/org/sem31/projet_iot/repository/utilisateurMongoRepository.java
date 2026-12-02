package org.sem31.projet_iot.repository;


import org.sem31.projet_iot.entites.utilisateurMongo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface utilisateurMongoRepository extends MongoRepository<utilisateurMongo,Integer> {

}
