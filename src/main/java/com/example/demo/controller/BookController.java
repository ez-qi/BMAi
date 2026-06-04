package com.example.demo.controller;
import com.example.demo.entity.Book;
import com.example.demo.mapper.BookMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {
    @Autowired
    private BookMapper bookMapper;

    // 图书列表（所有人可见）
    @GetMapping("/book/list")
    public String bookList(Model model) {
        model.addAttribute("bookList", bookMapper.findAll());
        return "book/list";
    }

    // 管理员：图书管理页面
    @GetMapping("/admin/book")
    public String adminBook(Model model) {
        model.addAttribute("bookList", bookMapper.findAll());
        return "admin/book";
    }

    // 管理员：添加图书
    @PostMapping("/admin/book/add")
    public String addBook(Book book, RedirectAttributes attr) {
        bookMapper.add(book);
        attr.addFlashAttribute("msg", "添加成功！");
        return "redirect:/admin/book";
    }

    // 管理员：删除图书
    @GetMapping("/admin/book/delete/{id}")
    public String deleteBook(@PathVariable Integer id, RedirectAttributes attr) {
        bookMapper.delete(id);
        attr.addFlashAttribute("msg", "删除成功！");
        return "redirect:/admin/book";
    }
}