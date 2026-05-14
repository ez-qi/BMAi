package com.example.demo.entity;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class LoginLog {
    private Integer id;
    private String username;
    private String ip;
    private LocalDateTime loginTime;
}