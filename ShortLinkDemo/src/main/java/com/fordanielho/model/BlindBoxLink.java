package com.fordanielho.model;

import com.fordanielho.enums.LinkType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * 盲盒链接
 *
 * @author daniel.ho
 * @date 2026年3月15日
 * @version
 *
 */
@Data
public class BlindBoxLink extends ShortLinkInfo {
    private List<String> urlList;
    private AtomicInteger remainingUses;

    public BlindBoxLink(String shortKey, List<String> urlList, int maxUses) {
        this.shortKey = shortKey;
        this.urlList = new ArrayList<>(urlList);
        this.remainingUses = new AtomicInteger(maxUses);
        this.type = LinkType.BLIND_BOX;
    }

    @Override
    public String resolve() {
        /**
         * 判断奖池耗尽或者断链
         */
        if (broken || remainingUses.get() <= 0) {
            throw new RuntimeException("Blind box expired");
        }
        remainingUses.decrementAndGet();
        int index = ThreadLocalRandom.current().nextInt(urlList.size());
        return urlList.get(index);
    }
}