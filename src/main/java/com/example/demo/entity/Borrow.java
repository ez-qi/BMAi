package com.example.demo.entity;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Borrow {
    private Integer id;
    private Integer userId;
    private String username;
    private Integer bookId;
    private String bookName;
    private LocalDateTime borrowTime;
    private LocalDateTime returnTime;
    private Integer status; // 1借阅中 2已归还
}