package com.fordanielho.shortlinkdemo;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fordanielho.service.impl.InMemoryLinkServiceImpl;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 短链控制器单元测试
 */
@SpringBootTest
@AutoConfigureMockMvc // 自动注入 MockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class) // 允许按顺序执行测试
class LinkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // 用于 Map 转 JSON

    private static String generatedShortKey = null; // 用于存储创建接口返回的 key

    /**
     * 测试 1: 调用创建短链接口
     */
    @Test
    @Order(1)
    void testCreateSimpleLink() throws Exception {
        // 1. 准备请求参数 (模拟之前的 http 请求 body)
        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("longUrl", "https://www.google.com");
        requestMap.put("channel", "junit_test");

        // 2. 执行 POST 请求
        MvcResult result = mockMvc.perform(post("/api/simple")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestMap)))
                .andExpect(status().isOk()) // 断言状态码 200
                .andReturn();

        // 3. 获取响应内容
        String responseString = result.getResponse().getContentAsString();
        System.out.println("创建接口响应: " + responseString);

        // 4. 解析响应 (假设返回的是纯文本短链 http://s.url/abc123)
        // 这里简单截取最后 6 位作为 key
        if (responseString != null && responseString.length() > 6) {
            generatedShortKey = responseString.substring(responseString.length() - 6);
            System.out.println("解析出短链 Key: " + generatedShortKey);
        }

        // 5. 断言返回结果包含域名
        Assertions.assertTrue(responseString.contains("http://s.url/"));


    }

    /**
     * 测试 2: 调用解析短链接口
     * 依赖测试 1 生成的 key
     */
    @Test
    @Order(2)
    void testResolveLink() throws Exception {
        // 确保上一步生成了 key
        Assertions.assertNotNull(generatedShortKey, "短链 Key 不能为空，请先运行创建测试");

        // 1. 执行 GET 请求 (模拟访问短链)
        MvcResult result = mockMvc.perform(get("/api/" + generatedShortKey)
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection()) // 断言是重定向 (302 或 301)
                .andReturn();

        // 2. 获取重定向地址
        String redirectUrl = result.getResponse().getHeader("Location");
        System.out.println("重定向目标地址: " + redirectUrl);

        // 3. 断言跳转地址正确
        Assertions.assertTrue(redirectUrl.contains("google.com"));
    }
}