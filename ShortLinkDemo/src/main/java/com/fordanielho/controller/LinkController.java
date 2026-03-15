package com.fordanielho.controller;

import com.fordanielho.service.LinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LinkController {

    @Autowired
    private LinkService linkService;

    // 生成普通短链
    @PostMapping("/simple")
    public ResponseEntity<String> simple(@RequestBody Map<String, String> request) {

        // 1. 先创建 Map 对象
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("channel", request.getOrDefault("channel", "default"));

        String result = linkService.generateSimple(
                request.get("longUrl"),
                paramMap
        );
        return ResponseEntity.ok(result);
    }

    // 生成盲盒
    @PostMapping("/blindbox")
    public ResponseEntity<String> blindbox(
            @RequestBody Map<String, Object> request) {
        java.util.List<String> urls = (java.util.List<String>) request.get("urls");
        int maxUses = Integer.parseInt(request.get("maxUses").toString());

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("channel", (String) request.getOrDefault("channel", "default"));

        String result = linkService.generateBlindBox(
                urls, maxUses,
                paramMap
        );
        return ResponseEntity.ok(result);
    }

    // 解析跳转
    @GetMapping("/{key}")
    public ResponseEntity<Void> redirect(@PathVariable String key) {
        try {
            String url = linkService.resolve(key);
            return ResponseEntity.status(302).header("Location", url).build();
        } catch (Exception e) {
            return ResponseEntity.status(410).build(); // Gone
        }
    }
}