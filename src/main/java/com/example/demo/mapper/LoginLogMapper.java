package com.example.demo.mapper;
import com.example.demo.entity.LoginLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface LoginLogMapper {
    @Insert("INSERT INTO login_log(username,ip,login_time) VALUES(#{username},#{ip},#{loginTime})")
    int add(LoginLog log);


    @Select("SELECT * FROM login_log ORDER BY login_time DESC")
    List<LoginLog> findAll();
}