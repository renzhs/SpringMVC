package com.cenyol.mybatisplus.test.service.impl;

import com.cenyol.mybatisplus.test.entity.User;
import com.cenyol.mybatisplus.test.mapper.UserMapper;
import com.cenyol.mybatisplus.test.service.IUserService;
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
