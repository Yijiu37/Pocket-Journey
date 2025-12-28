//package com.pocketj.interaction.config;
//
//import com.pocketj.interaction.model.userinfo.User;
//import io.lettuce.core.dynamic.annotation.Param;
//import org.springframework.data.neo4j.repository.Neo4jRepository;
//import org.springframework.data.neo4j.repository.query.Query;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//@Repository
//public interface NeoRepository extends Neo4jRepository<User, String> {
//
//    @Query("MATCH (u:User {id: $userId})<-[:FOLLOWS]-(f:User) RETURN f")
//    List<User> findFollowers(String userId);
//
//    @Query("MATCH (u:User {id: $userId})-[:FOLLOWS]->(f:User) RETURN f")
//    List<User> findFollowing(String userId);
//
//    @Query("MATCH (u:User {id: $userId})<-[:FOLLOWS]-(f:User) RETURN count(f)")
//    Integer countFollowers(String userId);
//
//    @Query("MATCH (u:User {id: $userId})-[:FOLLOWS]->(f:User) RETURN count(f)")
//    Integer countFollowing(String userId);
//
//    @Query("MATCH (f:User {id: $followerId}), (u:User {id: $userId}) " +
//            "MERGE (f)-[:FOLLOWS]->(u)")
//    void follow(String userId, String followerId);
//
//    @Query("MATCH (f:User {id: $followerId})-[r:FOLLOWS]->(u:User {id: $userId}) DELETE r")
//    void unfollow(String userId, String followerId);
//    @Query("MATCH (f:User {id: $followerId})-[r:FOLLOWS]->(u:User {id: $userId}) RETURN COUNT(r) > 0")
//    boolean isFollowing(@Param("userId") String userId, @Param("followerId") String followerId);
//
//}
