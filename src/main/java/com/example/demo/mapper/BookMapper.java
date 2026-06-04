package com.example.demo.mapper;
import com.example.demo.entity.Book;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface BookMapper {
    @Select("SELECT * FROM book ORDER BY id DESC")
    List<Book> findAll();

    @Select("SELECT * FROM book WHERE id=#{id}")
    Book findById(Integer id);

    @Insert("INSERT INTO book(book_name,author,publish,stock) VALUES(#{bookName},#{author},#{publish},#{stock})")
    int add(Book book);

    @Update("UPDATE book SET book_name=#{bookName},author=#{author},publish=#{publish},stock=#{stock} WHERE id=#{id}")
    int update(Book book);

    @Delete("DELETE FROM book WHERE id=#{id}")
    int delete(Integer id);

    @Update("UPDATE book SET stock=stock-1 WHERE id=#{id} AND stock>0")
    int reduceStock(Integer id);

    @Update("UPDATE book SET stock=stock+1 WHERE id=#{id}")
    int addStock(Integer id);
}