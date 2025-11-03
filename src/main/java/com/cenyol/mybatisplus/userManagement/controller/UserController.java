package com.cenyol.mybatisplus.userManagement.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.cenyol.mybatisplus.common.controller.CurdController;
import com.cenyol.mybatisplus.userManagement.entity.User;

/**
 * <p>
 *  控制器
 * </p>
 *
 * @author Cenyol
 * @since 2025-11-03
*/
@RestController
@RequestMapping("/userManagement/user")
public class UserController extends CurdController<User> {

}
