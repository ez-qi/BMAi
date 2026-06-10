package com.example.demo.controller;

import com.example.demo.entity.Book;
import com.example.demo.entity.Borrow;
import com.example.demo.entity.User;
import com.example.demo.mapper.BookMapper;
import com.example.demo.mapper.BorrowMapper;
import com.example.demo.mapper.LoginLogMapper;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private LoginLogMapper loginLogMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private BorrowMapper borrowMapper;

    // 用户管理
    @GetMapping("/user")
    public String userManagement(Model model) {
        model.addAttribute("userList", userMapper.findAll());
        return "admin/user";
    }

    @PostMapping("/user/toggle")
    public String toggleUser(@RequestParam Integer id, @RequestParam Integer status) {
        userMapper.updateStatus(id, status);
        return "redirect:/admin/user";
    }

    @GetMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable Integer id, RedirectAttributes attr) {
        userMapper.delete(id);
        attr.addFlashAttribute("msg", "删除成功！");
        return "redirect:/admin/user";
    }

    // 图书管理
    @GetMapping("/book")
    public String bookManagement(Model model) {
        model.addAttribute("bookList", bookMapper.findAll());
        return "admin/book";
    }

    @GetMapping("/book/edit/{id}")
    public String editBook(@PathVariable Integer id, Model model) {
        model.addAttribute("book", bookMapper.findById(id));
        return "admin/book_edit";
    }

    @PostMapping("/book/add")
    public String addBook(Book book, RedirectAttributes attr) {
        bookMapper.add(book);
        attr.addFlashAttribute("msg", "添加成功！");
        return "redirect:/admin/book";
    }

    @PostMapping("/book/update")
    public String updateBook(Book book, RedirectAttributes attr) {
        bookMapper.update(book);
        attr.addFlashAttribute("msg", "更新成功！");
        return "redirect:/admin/book";
    }

    @GetMapping("/book/delete/{id}")
    public String deleteBook(@PathVariable Integer id, RedirectAttributes attr) {
        bookMapper.delete(id);
        attr.addFlashAttribute("msg", "删除成功！");
        return "redirect:/admin/book";
    }

    // 借阅管理
    @GetMapping("/borrow")
    public String borrowManagement(Model model) {
        model.addAttribute("list", borrowMapper.findAll());
        return "admin/borrow";
    }

    @GetMapping("/borrow/forceReturn/{id}")
    public String forceReturn(@PathVariable Integer id, @RequestParam Integer bookId, RedirectAttributes attr) {
        if (borrowMapper.returnBook(id) > 0) {
            bookMapper.addStock(bookId);
            attr.addFlashAttribute("msg", "强制归还成功！");
        }
        return "redirect:/admin/borrow";
    }

    // 登录日志
    @GetMapping("/log")
    public String loginLog(Model model) {
        model.addAttribute("logList", loginLogMapper.findAll());
        return "admin/log";
    }
}