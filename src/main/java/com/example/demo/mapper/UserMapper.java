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

    @Select("SELECT * FROM user")
    List<User> list();

    @Update("UPDATE user SET password=#{password} WHERE id=#{id}")
    int updatePwd(@Param("id") Integer id, @Param("password") String password);

    @Update("UPDATE user SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Delete("DELETE FROM user WHERE id=#{id}")
    int delete(Integer id);

    // ========== 新增这行！解决 selectById 报错 ==========
    @Select("SELECT * FROM user WHERE id=#{id}")
    User selectById(Integer id);
    List<User> findAll();
}