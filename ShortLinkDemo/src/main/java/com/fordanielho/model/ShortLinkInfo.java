package com.fordanielho.model;

import com.fordanielho.enums.LinkType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 短链接信息基类
 * 定义了所有类型短链接共有的基础属性和核心行为
 * 使用抽象类以便子类继承通用字段并实现特定的解析逻辑
 * @author daniel.ho
 * @date 2026年3月15日
 * @version
 *
 */
@Data
public abstract class ShortLinkInfo {

    /**
     * 短链的唯一标识后缀
     * 例如在链接 "s.url/abc123" 中，"abc123" 即为 shortKey
     */
    protected String shortKey;
    /**
     * 短链的类型枚举
     * 用于区分不同业务场景的短链，例如：
     * - SIMPLE: 简单跳转
     - BLIND_BOX: 盲盒跳转
     * - QR_CODE: 二维码专用
     */
    protected LinkType type;
    /**
     * 来源追踪信息容器
     * 使用 ConcurrentHashMap 保证多线程环境下的线程安全
     * 用于存储渠道标识(channel)、来源媒介(utm_source)等统计用的键值对
     */
    protected Map<String, String> sourceInfo = new ConcurrentHashMap<>();
    /**
     * 链接状态标记
     * true 表示链接已失效（被封禁或删除），false 表示正常
     * 用于在不删除数据的情况下逻辑标记链接状态
     */
    protected boolean broken = false;
    /**
     * 链接创建时间
     * 记录该短链接被生成的精确时间
     */
    protected LocalDateTime createTime = LocalDateTime.now();
    /**
     * 解析短链的核心抽象方法
     * 子类必须实现此方法以定义具体的跳转逻辑
     *
     * @return 返回解析后的目标长链接地址 (String 类型)
     */
    public abstract String resolve();
}
