package ar.edu.utn.frba.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MongoSequenceService {

    private final MongoCollection<Document> counters;

    public MongoSequenceService(
            MongoClient mongoClient,
            @Value("${mongodb.database}") String database) {
        this.counters = mongoClient.getDatabase(database).getCollection("counters");
    }

    public long next(String sequence) {
        Document counter = counters.findOneAndUpdate(
                Filters.eq("_id", sequence),
                Updates.inc("value", 1L),
                new FindOneAndUpdateOptions()
                        .upsert(true)
                        .returnDocument(ReturnDocument.AFTER)
        );

        return counter.getLong("value");
    }
}
