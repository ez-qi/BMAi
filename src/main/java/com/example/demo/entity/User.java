package com.example.demo.entity;
import lombok.Data;
@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String email;
    private String role;
    private Integer status;

}
