package com.liubo.types.annotations;

import java.lang.annotation.*;

/**
 * @author 68
 * 2026/7/25 18:53
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Documented
public @interface DCCValue {

    String value() default "";
}
