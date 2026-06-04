package com.example.demo.entity;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Book {
    private Integer id;
    private String bookName;
    private String author;
    private String publish;
    private Integer stock;
    private LocalDateTime createTime;
}