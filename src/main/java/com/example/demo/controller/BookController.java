package com.example.demo.controller;

import com.example.demo.entity.Book;
import com.example.demo.mapper.BookMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BookController {

    @Autowired
    private BookMapper bookMapper;

    @GetMapping("/book/list")
    public String bookList(Model model) {
        model.addAttribute("bookList", bookMapper.findAll());
        return "book/list";
    }
}

