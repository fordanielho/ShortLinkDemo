package com.fordanielho.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * 测试主页
 *
 * @author daniel.ho
 * @date 2026年3月15日
 * @version
 *
 */
@RestController
public class IndexController {


    /**
     * 测试
     * @return
     */
    @RequestMapping("/")
    public String hello(){
        return "hello";
    }
}
