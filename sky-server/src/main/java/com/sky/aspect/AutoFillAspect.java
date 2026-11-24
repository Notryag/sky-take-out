package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Aspect
@Component
public class AutoFillAspect {

    @Before(value = "execution(* com.sky.mapper..*.*(..)) && @annotation(autoFill) && args(entity)",
            argNames = "autoFill,entity")
    public void fill(AutoFill autoFill, Object entity) {
        Objects.requireNonNull(entity, "@AutoFill 方法的实体参数不能为空");

        LocalDateTime now = LocalDateTime.now();
        Long currentUserId = BaseContext.getCurrentId();

        if (autoFill.value() == OperationType.INSERT) {
            setField(entity, AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class, now);
            setField(entity, AutoFillConstant.SET_CREATE_USER, Long.class, currentUserId);
        }

        setField(entity, AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class, now);
        setField(entity, AutoFillConstant.SET_UPDATE_USER, Long.class, currentUserId);
    }

    private <T> void setField(Object entity, String setter, Class<T> type, T value) {
        try {
            entity.getClass().getMethod(setter, type).invoke(entity, value);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("无法填充审计字段：" + entity.getClass().getName() + "." + setter, ex);
        }
    }
}
