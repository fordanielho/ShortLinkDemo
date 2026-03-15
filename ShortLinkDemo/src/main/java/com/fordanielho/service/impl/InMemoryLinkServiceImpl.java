package com.fordanielho.service.impl;

import com.fordanielho.model.BlindBoxLink;
import com.fordanielho.model.ShortLinkInfo;
import com.fordanielho.model.SimpleLink;
import com.fordanielho.service.LinkService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class InMemoryLinkServiceImpl implements LinkService {

    // 内存存储
    private final Map<String, ShortLinkInfo> storage = new ConcurrentHashMap<>();
    private static final String CHAR_SET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final Logger log = LoggerFactory.getLogger(InMemoryLinkServiceImpl.class);
    @Override
    public String generateSimple(String longUrl, Map<String, String> source) {
        if (longUrl == null || !longUrl.startsWith("http")) {
            throw new IllegalArgumentException("Invalid URL");
        }

        String shortKey;
        do {
            shortKey = generateShortKey();
        } while (storage.containsKey(shortKey));

        SimpleLink link = new SimpleLink(shortKey, longUrl);
        if (source != null) link.getSourceInfo().putAll(source);

        storage.put(shortKey, link);

        log.info("storage size:%i",storage.size()

        );
        log.info("键：%s，值:%s",shortKey,link);

        return "http://s.url/" + shortKey;
    }

    @Override
    public String generateBlindBox(java.util.List<String> longUrls, int maxUses, Map<String, String> source) {
        if (longUrls == null || longUrls.size() < 2) {
            throw new IllegalArgumentException("Blind box needs at least 2 URLs");
        }
        longUrls.forEach(this::validateUrl);

        String shortKey;
        do {
            shortKey = generateShortKey();
        } while (storage.containsKey(shortKey));

        BlindBoxLink link = new BlindBoxLink(shortKey, longUrls, maxUses);
        if (source != null) link.getSourceInfo().putAll(source);

        storage.put(shortKey, link);
        return "http://s.url/" + shortKey;
    }

    @Override
    public String resolve(String shortKey) {
        for (Map.Entry<String, ShortLinkInfo> entry : storage.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            System.out.println("键: " + key + ", 值: " + value);
        }



        ShortLinkInfo info = storage.get(shortKey);
        if (info == null) throw new RuntimeException("Link not found");
        return info.resolve();
    }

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

    private void validateUrl(String url) {
        if (url == null || !url.startsWith("http")) {
            throw new IllegalArgumentException("Invalid URL: " + url);
        }
    }
}