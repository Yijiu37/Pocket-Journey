package com.pocketj.interaction.config;



import com.pocketj.interaction.model.content.Content;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ContentRepository extends MongoRepository<Content, String> {
}

