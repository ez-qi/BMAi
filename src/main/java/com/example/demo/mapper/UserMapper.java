package com.example.demo.mapper;
import com.example.demo.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user WHERE username=#{username}")
    User findByUsername(String username);

    @Insert("INSERT INTO user(username,password,email,role,status) VALUES(#{username},#{password},#{email},'user',1)")
    int add(User user);

    @Update("UPDATE user SET password=#{password} WHERE id=#{id}")
    int updatePwd(@Param("id") Integer id, @Param("password") String password);

    @Update("UPDATE user SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Delete("DELETE FROM user WHERE id=#{id}")
    int delete(Integer id);

    @Select("SELECT * FROM user WHERE id=#{id}")
    User selectById(Integer id);

    // 保留findAll()，删除冗余的list()方法
    @Select("SELECT * FROM user")
    List<User> findAll();
}