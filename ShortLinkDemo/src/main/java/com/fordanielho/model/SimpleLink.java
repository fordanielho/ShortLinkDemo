package com.fordanielho.model;

import com.fordanielho.enums.LinkType;
import lombok.Data;

/**
 * 普通短链
 */
@Data
public class SimpleLink extends ShortLinkInfo {
    private String longUrl;

    public SimpleLink(String shortKey, String longUrl) {
        this.shortKey = shortKey;
        this.longUrl = longUrl;
        this.type = LinkType.SIMPLE;
    }

    @Override
    public String resolve() {
        if (broken) throw new RuntimeException("Link is broken");
        return longUrl;
    }
}