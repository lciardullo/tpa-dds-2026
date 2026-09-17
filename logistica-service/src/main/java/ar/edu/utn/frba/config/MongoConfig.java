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
        return MongoClients.create(new ConnectionString(uri));
    }

    @Bean
    Datastore datastore(
            MongoClient mongoClient,
            @Value("${mongodb.database}") String database) {
        MorphiaConfig config = MorphiaConfig.load().database(database);
        return Morphia.createDatastore(mongoClient, config);
    }
}
