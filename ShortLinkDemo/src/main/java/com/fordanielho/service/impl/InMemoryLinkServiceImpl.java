package com.fordanielho.service.impl;

import com.fordanielho.model.*;
import com.fordanielho.service.LinkService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.fordanielho.constants.ShortLinkConstants.LINK_PRE;



@Service
public class InMemoryLinkServiceImpl implements LinkService {

    /**
     *  内存存储容器，线程安全，用于存放短链Key与短链对象的映射
     */
    private final Map<String, ShortLinkInfo> storage = new ConcurrentHashMap<>();
    /**
     *  Base62 字符集，用于生成短链后缀 (避免生成容易混淆的字符如 0/O, 1/l 等)
     *  url里不用base64字符集，因为特殊符合在url里会产生歧义
     */
    private static final String CHAR_SET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final Logger log = LoggerFactory.getLogger(InMemoryLinkServiceImpl.class);


    /**
     * 生成简单跳转短链接
     *
     * @param request 包含长链接和渠道信息的请求对象
     * @return 完整的短链接地址
     */
    @Override
    public String generateSimple(ShortLinkSimpleRequest request) {
        String longUrl = request.getLongUrl();
        String source = request.getChannel();
        validateUrl(longUrl);
        // 生成唯一的短链后缀
        String shortKey;
        do {
            shortKey = generateShortKey();
        } while (storage.containsKey(shortKey));


        // 创建简单链接对象
        SimpleLink link = new SimpleLink(shortKey, longUrl);
        // 如果渠道信息不为空，则将其放入来源信息中
        if (!Objects.isNull(source)) {
            link.getSourceInfo().putAll(objectToMap(source));
        }
        storage.put(shortKey, link);

        log.info("Simple link generated. Key: {}, URL: {}", shortKey, longUrl);
        return LINK_PRE + shortKey;
    }
    /**
     * 生成盲盒跳转短链接
     *
     * @param request 包含目标链接列表、最大使用次数和渠道信息的请求对象
     * @return 完整的短链接地址
     */
    @Override
    public String generateBlindBox(BlindBoxRequest request) {
        List<String> longUrls = request.getLongUrls();
        Integer maxUses = request.getMaxUses();
        String source = request.getChannel();
        // 校验盲盒链接数量（至少需要2个才能称为盲盒）
        if (Objects.isNull(longUrls) || longUrls.size() < 2) {
            throw new IllegalArgumentException("Blind box needs at least 2 URLs");
        }
        longUrls.forEach(this::validateUrl);
        // 生成唯一的短链后缀
        String shortKey;
        do {
            shortKey = generateShortKey();
        } while (storage.containsKey(shortKey));

        // 创建盲盒链接对象
        BlindBoxLink link = new BlindBoxLink(shortKey, longUrls, maxUses);
        if (!Objects.isNull(source)) {
            link.getSourceInfo().putAll(objectToMap(source));
        }
        // 存入内存存储
        storage.put(shortKey, link);
        log.info("BlindBox link generated. Key: {}, Count: {}", shortKey, longUrls.size());
        return LINK_PRE + shortKey;
    }
    /**
     * 解析短链接，获取目标长链接
     *
     * @param shortKey 短链后缀
     * @return 目标长链接
     * @throws RuntimeException 如果链接不存在
     */
    @Override
    public String resolve(String shortKey) {
        ShortLinkInfo info = storage.get(shortKey);
        if (info == null) throw new RuntimeException("Link not found");
        return info.resolve();
    }
    /**
     * 标记链接为失效状态
     *
     * @param shortKey 短链后缀
     */
    @Override
    public void markBroken(String shortKey) {
        ShortLinkInfo info = storage.get(shortKey);
        if (info != null) info.setBroken(true);
    }

    @Override
    public ShortLinkInfo query(String shortKey) {
        return storage.get(shortKey);
    }

    private String generateShortKey() {
        long num = System.nanoTime() + ThreadLocalRandom.current().nextLong(1000);
        StringBuilder sb = new StringBuilder();
        while (num > 0) {
            sb.append(CHAR_SET.charAt((int) (num % 62)));
            num /= 62;
        }
        return sb.length() < 6 ? (sb.toString() + "aaaaaa").substring(0, 6) : sb.substring(0, 6);
    }
    /**
     * URL格式校验
     *
     * @param url 待校验的URL
     * @throws IllegalArgumentException 如果URL为空或格式不正确
     */
    private void validateUrl(String url) {
        if (url == null || !url.startsWith("http")) {
            throw new IllegalArgumentException("Invalid URL: " + url);
        }
    }
    /**
     * 将渠道字符串转换为Map (辅助方法)
     *
     * @param source 渠道字符串
     * @return 包含渠道信息的Map
     */
    private Map<String,String> objectToMap(String source){
        Map<String,String> map = new HashMap<>();
        map.put("channel",source);
        return map;
    }

}