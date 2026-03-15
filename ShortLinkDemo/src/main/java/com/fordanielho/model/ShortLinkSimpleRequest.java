package com.fordanielho.model;

import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.fordanielho.constants.ShortLinkConstants.DEFAULT_CHANNEL;

/**
 *
 * 短连接相关接口请求体
 *
 * @author daniel.ho
 * @date 2026年3月15日
 * @version
 *
 */
@Data
public class ShortLinkSimpleRequest {




    /**
     * 需要缩短的原始长链接 (必填)
     */
    private String longUrl;

    /**
     * 渠道标识，用于统计来源 (选填)
     */
    private String channel;


    public ShortLinkSimpleRequest validate(){
        if(StringUtils.isEmpty(this.getLongUrl())){
            throw new IllegalArgumentException("longUrl is empty");
        }
        return this;
    }


    public ShortLinkSimpleRequest init(){
        if(StringUtils.isEmpty(this.getChannel())){
            setChannel(DEFAULT_CHANNEL);
        }
        return this;
    }



}
