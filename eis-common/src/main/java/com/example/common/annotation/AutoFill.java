package com.example.common.annotation;

import com.example.common.enumeration.OperationType;  // 导入正确的枚举
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    OperationType value();  // 使用 OperationType，不是 JSONPatch.OperationType
}