package com.cenyol.mybatisplus.userManagement.service.impl;

import com.cenyol.mybatisplus.userManagement.entity.User;
import com.cenyol.mybatisplus.userManagement.mapper.UserMapper;
import com.cenyol.mybatisplus.userManagement.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Cenyol
 * @since 2025-11-03
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

}
