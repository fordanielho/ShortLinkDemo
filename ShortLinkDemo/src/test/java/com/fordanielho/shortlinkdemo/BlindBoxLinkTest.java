package com.fordanielho.shortlinkdemo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.*;

import static com.fordanielho.constants.ShortLinkConstants.LINK_PRE;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 盲盒链接控制器单元测试
 * 测试盲盒链接的创建、随机跳转及渠道参数功能
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BlindBoxLinkTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String generatedShortKey = null;

    /**
     * 测试 1: 创建盲盒链接
     * 验证接口能否成功接收包含多个 URL 的请求并生成短链
     */
    @Test
    @Order(1)
    void testCreateBlindBoxLink() throws Exception {
        // 1. 准备请求参数 (BlindBoxRequest 结构)
        Map<String, Object> requestMap = new HashMap<>();
        // 盲盒必须至少包含2个链接
        requestMap.put("longUrls", Arrays.asList(
                "https://www.google.com",
                "https://www.github.com"
        ));
        requestMap.put("maxUses", 5); // 设置最大使用次数
        requestMap.put("channel", "blindbox_junit");

        // 2. 执行 POST 请求到盲盒创建接口
        // 注意：根据你的整理代码，盲盒接口路径是 /api/link/blindbox
        MvcResult result = mockMvc.perform(post("/api/blindbox")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestMap)))
                .andExpect(status().isOk())
                .andReturn();

        // 3. 获取响应内容 (短链 URL)
        String responseString = result.getResponse().getContentAsString();
        System.out.println("盲盒创建响应: " + responseString);

        // 4. 解析出 Key (截取最后6位)
        if (responseString != null && responseString.length() >= 6) {
            generatedShortKey = responseString.substring(responseString.length() - 6);
            System.out.println("生成的盲盒 Key: " + generatedShortKey);
        }

        // 5. 断言生成的短链包含预期前缀
        Assertions.assertTrue(responseString.contains(LINK_PRE));
    }

    /**
     * 测试 2: 解析盲盒链接 (验证随机跳转逻辑)
     * 由于盲盒是随机的，我们无法断言具体跳转到哪一个，
     * 但可以验证跳转目标必须在我们预设的列表中
     */
    @Test
    @Order(2)
    void testResolveBlindBoxLink() throws Exception {
        Assertions.assertNotNull(generatedShortKey, "请先运行创建测试");

        // 预设的盲盒目标列表
        List<String> expectedTargets = Arrays.asList("google.com", "github.com");

        // 1. 执行 GET 请求
        MvcResult result = mockMvc.perform(get("/api/" + generatedShortKey)
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        // 2. 获取跳转地址
        String redirectUrl = result.getResponse().getHeader("Location");
        System.out.println("盲盒跳转目标: " + redirectUrl);

        // 3. 验证逻辑：跳转地址必须包含预设列表中的某一个
        boolean isValidTarget = expectedTargets.stream()
                .anyMatch(redirectUrl::contains);

        Assertions.assertTrue(isValidTarget,
                "跳转地址不在盲盒预设列表中: " + redirectUrl);
    }

    /**
     * 测试 3: 验证渠道信息 (Source Info)
     * 验证创建时传入的 channel 参数是否正确存储
     */
    @Test
    @Order(3)
    void testBlindBoxSourceInfo() throws Exception {
        Assertions.assertNotNull(generatedShortKey, "请先运行创建测试");

        // 1. 调用查询详情接口 (假设 /api/link/info/{key} 可以查询详情)
        // 如果你的代码中没有这个接口，可以忽略此测试或补充接口
        MvcResult result = mockMvc.perform(get("/api/info/" + generatedShortKey))
                .andExpect(status().isOk())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        System.out.println("详情查询响应: " + responseJson);

        // 2. 验证返回的 JSON 中包含 "channel":"blindbox_junit"
        // (这里简化处理，实际可能需要解析 JSON 树)
        Assertions.assertTrue(responseJson.contains("\"channel\""));
        Assertions.assertTrue(responseJson.contains("\"blindbox_junit\""));
    }
}