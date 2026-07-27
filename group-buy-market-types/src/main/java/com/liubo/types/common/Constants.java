package com.liubo.types.common;

public class Constants {

    public final static String SPLIT = ",";
    public final static String COLON = ":";

    /**
     * Ids 生成策略枚举
     */
    public enum Ids {
        /**
         * 雪花算法
         */
        SnowFlake,
        /**
         * 日期算法
         */
         ShortCode,
        /**
         * 随机算法
         */
        RandomNumeric;
    }
}
