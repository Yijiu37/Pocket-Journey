package com.pocketj.interaction.service;

import com.pocketj.interaction.exception.UserAlreadyExistsException;
import com.pocketj.interaction.model.auth.User;
import com.pocketj.interaction.model.auth.UserLoginDTO;
import com.pocketj.interaction.model.auth.UserRegisterDTO;
import com.pocketj.interaction.model.userinfo.UserInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import com.pocketj.interaction.mapper.UserMapper;
import com.pocketj.interaction.exception.*;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserMapper userMapper;
    @Autowired
    private final RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private UserInfoService userInfoService;

    //    public Result<User> register(UserDTO userDTO) {
    public String register(UserRegisterDTO userDTO) {
        // 首先检查这个注册的用户是否已经存在
        log.info("要检查的Username：{}", userDTO.getNickname());
        User existingUser = userMapper.findByNickName(userDTO.getNickname());
        if (existingUser != null) {
            log.info("检查到存在用户！");
            throw new UserAlreadyExistsException("用户昵称已经存在");
        }
        userDTO.setPassword(DigestUtils.md5DigestAsHex(userDTO.getPassword().getBytes()));
        User user=new User();
        //对象属性拷贝
        BeanUtils.copyProperties(userDTO,user);
        user.setSex(userDTO.getGender());
        //设置帐号状态
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setRole("USER"); // Default role
        log.info("准备插入新用户：{}", user);
        userMapper.save(user);  // 检查这里是否被调用
        String userid =userMapper.getLastInsertedUserId(user);
        log.info("新用户插入成功");
        userInfoService.setDetailedUserInfo(userid,user);
        return userid;
    }
    public User login(UserLoginDTO userLoginDTO){
        String userid = userLoginDTO.getUserid();
        String password = userLoginDTO.getPassword();
        //1、根据用户名查询数据库中的数据
        User user = userMapper.findByUserId(userid);
        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (user == null) {
            log.info("用户名不存在");
            throw new AccountNotFoundException("用户名不存在");
        }
        password= DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(user.getPassword())) {
            //密码错误
            log.info("密码错误");
            throw new PasswordErrorException("密码错误");
        }
        if (user.getStatus() == 0) {
            //账号被锁定
            log.info("账户被锁定");
            throw new AccountLockedException("账户被锁定");
        }
        //3、返回实体对象
        return user;
    }
}
