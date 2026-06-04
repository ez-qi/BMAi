package com.example.demo.controller;
import com.example.demo.entity.Borrow;
import com.example.demo.entity.User;
import com.example.demo.mapper.BookMapper;
import com.example.demo.mapper.BorrowMapper;
import com.example.demo.util.UserUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class BorrowController {
    @Autowired
    private BorrowMapper borrowMapper;
    @Autowired
    private BookMapper bookMapper;

    // 个人借阅记录
    @GetMapping("/borrow/my")
    public String myBorrow(Model model, HttpSession session) {
        User user = UserUtil.getLoginUser(session);
        List<Borrow> list = borrowMapper.findByUserId(user.getId());
        model.addAttribute("list", list);
        return "borrow/my";
    }

    // 管理员：全部借阅记录
    @GetMapping("/admin/borrow")
    public String allBorrow(Model model) {
        model.addAttribute("list", borrowMapper.findAll());
        return "admin/borrow";
    }

    // 借阅图书
    @GetMapping("/borrow/add/{id}")
    public String borrowBook(@PathVariable Integer id, HttpSession session, RedirectAttributes attr) {
        User user = UserUtil.getLoginUser(session);
        if (bookMapper.reduceStock(id) <= 0) {
            attr.addFlashAttribute("msg", "图书库存不足！");
            return "redirect:/book/list";
        }
        Borrow borrow = new Borrow();
        borrow.setUserId(user.getId());
        borrow.setUsername(user.getUsername());
        borrow.setBookId(id);
        borrow.setBookName(bookMapper.findById(id).getBookName());
        borrowMapper.add(borrow);
        attr.addFlashAttribute("msg", "借阅成功！");
        return "redirect:/book/list";
    }

    // 归还图书
    @GetMapping("/borrow/return/{id}")
    public String returnBook(@PathVariable Integer id, @RequestParam Integer bookId) {
        borrowMapper.returnBook(id);
        bookMapper.addStock(bookId);
        return "redirect:/borrow/my";
    }
}