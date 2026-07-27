package com.liubo.domain.support.ids.policy;

import com.liubo.domain.support.IIdGenerator;
import com.liubo.types.common.Constants;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @author 68
 * 2026/7/18 10:34
 */
@Component
public class ShortCode implements IIdGenerator {
    @Override
    public Constants.Ids getType() {
        return Constants.Ids.ShortCode;
    }

    @Override
    public long nextId() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int week = calendar.get(Calendar.WEEK_OF_YEAR);
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        // 打乱排序：2020年为准 + 小时 + 周期 + 日 + 三位随机数
        StringBuilder idStr = new StringBuilder();
        idStr.append(String.format("%02d", year - 2020));
        idStr.append(String.format("%02d", hour));
        idStr.append(String.format("%02d", week));
        idStr.append(day);
        idStr.append(String.format("%03d", ThreadLocalRandom.current().nextInt(1000)));
        return Long.parseLong(idStr.toString());
    }
}
