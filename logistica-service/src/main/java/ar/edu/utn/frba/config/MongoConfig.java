package ar.edu.utn.frba.config;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.config.MorphiaConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoConfig {

    @Bean(destroyMethod = "close")
    MongoClient mongoClient(@Value("${mongodb.uri}") String uri) {
        return MongoClients.create(com.mongodb.MongoClientSettings.builder().applyConnectionString(new ConnectionString(uri))
                .writeConcern(com.mongodb.WriteConcern.MAJORITY.withJournal(true)).build());
    }

    @Bean
    Datastore datastore(
            MongoClient mongoClient,
            @Value("${mongodb.database}") String database) {
        MorphiaConfig config = MorphiaConfig.load().database(database);
        var entregas = mongoClient.getDatabase(database).getCollection("entregas");
        entregas.createIndex(com.mongodb.client.model.Indexes.ascending("idDonacionSegmentada"));
        entregas.updateMany(
                com.mongodb.client.model.Filters.exists("revision", false), com.mongodb.client.model.Updates.set("revision", 1L));
        return Morphia.createDatastore(mongoClient, config);
    }
}
