package com.fordanielho.model;

import com.fordanielho.enums.LinkType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
public abstract class ShortLinkInfo {
    protected String shortKey;
    protected LinkType type;
    protected Map<String, String> sourceInfo = new ConcurrentHashMap<>();
    protected boolean broken = false;
    protected LocalDateTime createTime = LocalDateTime.now();

    public abstract String resolve();
}
