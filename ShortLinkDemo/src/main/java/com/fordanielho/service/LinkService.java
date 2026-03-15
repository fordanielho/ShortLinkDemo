package com.fordanielho.service;



import com.fordanielho.model.BlindBoxRequest;
import com.fordanielho.model.ShortLinkInfo;
import com.fordanielho.model.ShortLinkSimpleRequest;

public interface LinkService {
    String generateSimple(ShortLinkSimpleRequest request);
    String generateBlindBox(BlindBoxRequest request);
    String resolve(String shortKey);
    void markBroken(String shortKey);
    ShortLinkInfo query(String shortKey);
}