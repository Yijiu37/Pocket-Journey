package com.pocketj.interaction.mapper;


import com.pocketj.interaction.model.auth.User;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.jdbc.SQL;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE userid = #{userid}")
    User findByUserId(String userid);

    @Select("SELECT * FROM user WHERE nickname = #{nickname}")
    User findByNickName(String nickname);

    @InsertProvider(type = UserSqlProvider.class, method = "insertUser")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "userid")  // 获取生成的主键
    void save(User user);

    @Select("SELECT userid FROM user WHERE nickname = #{nickname} AND password = #{password} ORDER BY create_time DESC LIMIT 1")
    String getLastInsertedUserId(User user);

    class UserSqlProvider {
        public String insertUser(User user) {
            return new SQL() {{
                INSERT_INTO("user");
                VALUES("nickname", "#{nickname}");
                VALUES("password", "#{password}");
                VALUES("phone", "#{phone}");
                VALUES("sex", "#{sex}");
                VALUES("role", "#{role}");
                VALUES("status", "#{status}");
                VALUES("create_time", "#{createTime}");
                VALUES("update_time", "#{updateTime}");
            }}.toString();
        }
    }


//    @InsertProvider(type = UserSqlProvider.class, method = "insertUser")
//    void save(User user);
//
//    class UserSqlProvider {
//        public String insertUser(User user) {
//            return new SQL() {{
//                INSERT_INTO("user");
//                VALUES("nickname", "#{nickname}");
//                VALUES("password", "#{password}");
//                VALUES("phone", "#{phone}");
//                VALUES("sex", "#{sex}");
//                VALUES("role", "#{role}");
//                VALUES("status", "#{status}");
//                VALUES("create_time", "#{createTime}");
//                VALUES("update_time", "#{updateTime}");
//            }}.toString();
//        }
//    }
}
