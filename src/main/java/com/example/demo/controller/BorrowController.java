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

@Controller
public class BorrowController {

    @Autowired
    private BorrowMapper borrowMapper;
    @Autowired
    private BookMapper bookMapper;

    @GetMapping("/borrow/my")
    public String myBorrow(Model model, HttpSession session) {
        User user = UserUtil.getLoginUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("list", borrowMapper.findByUserId(user.getId()));
        return "borrow/my";
    }

    @GetMapping("/borrow/add/{id}")
    public String borrowBook(@PathVariable Integer id, HttpSession session, RedirectAttributes attr) {
        User user = UserUtil.getLoginUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        if (bookMapper.reduceStock(id) <= 0) {
            attr.addFlashAttribute("msg", "库存不足！");
            return "redirect:/book/list";
        }

        Borrow borrow = new Borrow();
        borrow.setUserId(user.getId());
        borrow.setUsername(user.getUsername());
        borrow.setBookId(id);
        borrow.setBookName(bookMapper.findById(id).getBookName());
        borrowMapper.add(borrow);

        attr.addFlashAttribute("msg", "借阅成功！");
        return "redirect:/borrow/my";
    }

    @GetMapping("/borrow/return/{id}")
    public String returnBook(@PathVariable Integer id, @RequestParam Integer bookId, RedirectAttributes attr) {
        if (borrowMapper.returnBook(id) > 0) {
            bookMapper.addStock(bookId);
            attr.addFlashAttribute("msg", "归还成功！");
        }
        return "redirect:/borrow/my";
    }
}