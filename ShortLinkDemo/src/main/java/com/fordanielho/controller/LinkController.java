package com.fordanielho.controller;

import com.fordanielho.model.BlindBoxRequest;
import com.fordanielho.model.ShortLinkInfo;
import com.fordanielho.model.ShortLinkSimpleRequest;
import com.fordanielho.service.LinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 短连接相关接口
 *
 * @author daniel.ho
 * @date 2026年3月15日
 * @version
 *
 */
@RestController
@RequestMapping("/api")
public class LinkController {

    @Autowired
    private LinkService linkService;


    /**
     * 生成普通短链
     * @param request 链接参数
     * @return
     */
    @PostMapping("/simple")
    public ResponseEntity<String> simple(@RequestBody ShortLinkSimpleRequest request) {

        request.validate().init();

        String result = linkService.generateSimple(request);
        return ResponseEntity.ok(result);
    }


    /**
     * 生成盲盒
     * @param request
     * @return
     */
    @PostMapping("/blindbox")
    public ResponseEntity<String> blindbox(
            @RequestBody BlindBoxRequest request) {
        request.validate().init();

        String result = linkService.generateBlindBox(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 解析跳转
     * @param key
     * @return
     */
    @GetMapping("/{key}")
    public ResponseEntity<Void> redirect(@PathVariable String key) {
        try {
            String url = linkService.resolve(key);
            return ResponseEntity.status(302).header("Location", url).build();
        } catch (Exception e) {
            return ResponseEntity.status(410).build(); // Gone
        }
    }


    /**
     * 
     * @param shortKey
     * @return
     */
    @GetMapping("/info/{shortKey}")
    public ShortLinkInfo getInfo(@PathVariable String shortKey) {
        return linkService.query(shortKey);
    }
}