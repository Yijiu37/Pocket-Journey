package com.pocketj.interaction.controller;

import com.pocketj.interaction.service.UserInfoService;
import com.pocketj.interaction.service.UserService;
import com.pocketj.interaction.util.*;
import com.pocketj.interaction.model.auth.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
//@RequiredArgsConstructor
//@CrossOrigin(origins = "*") // 允许所有来源（不推荐生产环境使用）

@Slf4j
public class AuthController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private UserInfoService userInfoService;

    /**
     * 登录
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户登录：{}", userLoginDTO);
        User user = userService.login(userLoginDTO);
        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();

        claims.put("userId", user.getUserid());
        String token = JwtUtil.generateToken(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);
        UserLoginVO userLoginVO = UserLoginVO.builder()
                .userid(user.getUserid())
                .nickname(user.getNickname())
                .avatar(userInfoService.getUserInfo(userLoginDTO.getUserid()).getAvatar())
                .phone(user.getPhone())
                .gender(user.getSex())
                .token(token)
                .build();
        log.info("用户登陆成功，返回{}",userLoginVO);
        String role = user.getRole();
        if(role.equals("USER")){
            return Result.success(userLoginVO);
        }
        return Result.admin(userLoginVO);
    }

    /**
     * 退出账号
     * @return
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }

    /**
     * 注册，多填信息
     * @param userRegisterDTO
     * @return
     */
    @PostMapping("/register")
    public Result<UserRegisterVO> register(@RequestBody UserRegisterDTO userRegisterDTO) {
        log.info("收到注册请求: {}", userRegisterDTO);
        // 调用 userService.register 获取结果
//        Result<User> result = userService.register(userDTO);
        String userId = userService.register(userRegisterDTO);
        log.info("注册成功！");
        return Result.success(new UserRegisterVO(userId));
    }


}
