package com.liubo.config;

import cn.hutool.core.util.StrUtil;
import com.liubo.types.annotations.DCCValue;
import com.liubo.types.common.Constants;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author 68
 * 2026/7/25 19:00
 */
@Slf4j
@Configuration
public class DCCValueBeanFactory implements BeanPostProcessor {
    private static final String BASE_CONFIG_PATH = "group_buy_market_dcc_";

    private final RedissonClient redissonClient;

    private final Map<String, Object> dccObjGroup = new ConcurrentHashMap<>();

    public DCCValueBeanFactory(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    @Bean("dccTopic")
    public RTopic dccTopic(RedissonClient redissonClient) {
        RTopic topic = redissonClient.getTopic("group_buy_market_dcc");
        topic.addListener(String.class, (channel, msg) -> {
            // 获取对应的字段名和value
            String[] split = msg.split(Constants.SPLIT);
            // 获取值
            String attribute = split[0];
            String key = BASE_CONFIG_PATH + attribute;
            String value = split[1];
            // 判断缓存里面是否存在这个字段
            RBucket<Object> bucket = redissonClient.getBucket(key);
            if (!bucket.isExists()) return;
            bucket.set(value);
            // 判断dccObjGroup是否存在
            Object objBean = dccObjGroup.get(key);
            if (objBean == null) return;
            // 反射赋值
            try {
                Field declaredField = objBean.getClass().getDeclaredField(attribute);
                declaredField.setAccessible(true);
                declaredField.set(objBean, value);
                log.info("DCC 节点监听，动态设置值 {} {}", key, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        });
        return topic;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        // 判断是否为aop对象
        Class<?> targetBeanClass = bean.getClass();
        Object targetBeanObject = bean;
        if (AopUtils.isAopProxy(bean)) {
            targetBeanObject = AopProxyUtils.getSingletonTarget(bean);
            targetBeanClass = AopUtils.getTargetClass(bean);
        }
        // 循环遍历字段
        Field[] declaredFields = targetBeanClass.getDeclaredFields();
        for (Field field : declaredFields) {
            // 判断是否有dcc注解
            if (!field.isAnnotationPresent(DCCValue.class)) {
                continue;
            }
            DCCValue dccValue = field.getAnnotation(DCCValue.class);

            String value = dccValue.value();
            if (StrUtil.isBlank(value)) {
                throw new RuntimeException(field.getName() + " @DCCValue is not config value config case 「isSwitch/isSwitch:1」");
            }
            String[] splits = value.split(Constants.COLON);
            String key = BASE_CONFIG_PATH.concat(splits[0]);
            String defaultValue = splits.length == 2 ? splits[1] : null;
            // 设置值
            String setValue = defaultValue;
            try {
                // 如果为空则抛出异常
                if (StrUtil.isBlank(defaultValue)) {
                    throw new RuntimeException("dcc config error " + key + " is not null - 请配置默认值！");
                }
                // Redis 操作，判断配置Key是否存在，不存在则创建，存在则获取最新值
                RBucket<String> bucket = redissonClient.getBucket(key);
                boolean exists = bucket.isExists();
                if (!exists) {
                    bucket.set(defaultValue);
                } else {
                    setValue = bucket.get();
                }
                field.setAccessible(true);
                field.set(targetBeanObject, setValue);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            dccObjGroup.put(key, targetBeanObject);
        }
        return targetBeanObject;
    }
}
