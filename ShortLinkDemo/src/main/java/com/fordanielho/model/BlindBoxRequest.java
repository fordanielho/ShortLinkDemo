package com.fordanielho.model;

import lombok.Data;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.fordanielho.constants.ShortLinkConstants.DEFAULT_CHANNEL;

/**
 *
 * 盲盒链接请求体
 *
 * @author daniel.ho
 * @date 2026年3月15日
 * @version
 *
 */
@Data
public class BlindBoxRequest {
    /**
     * 需要缩短的原始长链接 (必填)
     */
    private List<String> longUrls;

    private Integer maxUses;


    /**
     * 渠道标识，用于统计来源 (选填)
     */
    private String channel;


    public BlindBoxRequest validate(){
        if(CollectionUtils.isEmpty(this.getLongUrls())){
            throw new IllegalArgumentException("longUrl is empty");
        }
        return this;
    }


    public BlindBoxRequest init(){
        if(StringUtils.isEmpty(this.getChannel())){
            setChannel(DEFAULT_CHANNEL);
        }
        return this;
    }

}
