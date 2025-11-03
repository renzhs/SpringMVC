package com.cenyol.mybatisplus.test.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.cenyol.mybatisplus.common.controller.CurdController;
import com.cenyol.mybatisplus.test.entity.Class;

/**
 * <p>
 *  控制器
 * </p>
 *
 * @author Cenyol
 * @since 2025-11-03
*/
@RestController
@RequestMapping("/test/class")
public class ClassController extends CurdController<Class> {

}
