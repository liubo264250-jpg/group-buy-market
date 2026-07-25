    package com.liubo.infrastructure.dcc;

    import com.liubo.types.annotations.DCCValue;
    import org.springframework.stereotype.Service;

    /**
     * @author 68
     * 2026/7/25 18:55
     */
    @Service
    public class DCCService {
        /**
         * 降级开关 0关闭、1开启
         */
        @DCCValue("downgradeSwitch:0")
        private String downgradeSwitch;
        /**
         * 切流量
         */
        @DCCValue("cutRange:100")
        private String cutRange;

        public boolean isDowngradeSwitch() {
            return "1".equals(downgradeSwitch);
        }

        public boolean isCutRange(String userId) {
            // 计算哈希码的绝对值
            int hashCode = Math.abs(userId.hashCode());

            // 获取最后两位
            int lastTwoDigits = (hashCode % 100) + 1;

            // 判断是否在切量范围内
            return lastTwoDigits <= Integer.parseInt(cutRange);
        }
    }
