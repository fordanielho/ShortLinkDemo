package com.fordanielho.service;



import com.fordanielho.model.ShortLinkInfo;

import java.util.Map;

public interface LinkService {
    String generateSimple(String longUrl, Map<String, String> source);
    String generateBlindBox(java.util.List<String> longUrls, int maxUses, Map<String, String> source);
    String resolve(String shortKey);
    void markBroken(String shortKey);
    ShortLinkInfo query(String shortKey);
}