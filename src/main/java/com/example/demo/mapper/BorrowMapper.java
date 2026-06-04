package com.example.demo.mapper;
import com.example.demo.entity.Borrow;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface BorrowMapper {
    @Insert("INSERT INTO borrow(user_id,username,book_id,book_name,status) VALUES(#{userId},#{username},#{bookId},#{bookName},1)")
    int add(Borrow borrow);

    @Update("UPDATE borrow SET status=2,return_time=NOW() WHERE id=#{id}")
    int returnBook(Integer id);

    @Select("SELECT * FROM borrow WHERE user_id=#{userId} ORDER BY id DESC")
    List<Borrow> findByUserId(Integer userId);

    @Select("SELECT * FROM borrow ORDER BY id DESC")
    List<Borrow> findAll();
}