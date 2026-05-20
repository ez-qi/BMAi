package com.example.demo.service;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    // 新增：根据用户名查询用户（登录核心方法）
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    public User login(String username, String password){
        User user = userMapper.findByUsername(username);
        if(user == null || user.getStatus() == 0) return null;
        return encoder.matches(password, user.getPassword()) ? user : null;
    }

    public boolean register(User user){
        if(userMapper.findByUsername(user.getUsername()) != null) return false;
        user.setPassword(encoder.encode(user.getPassword()));
        return userMapper.add(user) > 0;
    }

    public boolean updatePwd(Integer id, String oldPwd, String newPwd) {
        // 1. 根据ID查询用户（现在selectById方法存在了，不会报错）
        User user = userMapper.selectById(id);
        // 2. 校验原密码是否正确
        if (user == null || !encoder.matches(oldPwd, user.getPassword())) {
            return false;
        }
        // 3. 加密新密码并更新
        String encodeNewPwd = encoder.encode(newPwd);
        return userMapper.updatePwd(id, encodeNewPwd) > 0;
    }
}