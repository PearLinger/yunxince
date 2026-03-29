package com.yunxince.intelligentsoul.utils;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/10 11:53
 */

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Bean 工具类
 *
 * @author yangch
 */
@Slf4j
public class BeanUtil extends org.springframework.beans.BeanUtils {


    /**
     * 列表转换
     *
     * @param result
     * @param convert
     * @return {@link List }<{@link R }>
     */
    public static  <R,T>  List<R> convertList(List<T> result, Function<T, R> convert) {
        if (result == null || result.isEmpty()) {
            return new ArrayList<>();
        }
        List<R> list = new ArrayList<>(result.size());
        for (T t : result) {
            list.add(convert.apply(t));
        }
        return list;
    }


    /**
     * Bean属性复制工具方法。
     */
    public static void copyProperties(Object source,Object target) {
        try {
            org.springframework.beans.BeanUtils.copyProperties(source,target);
        } catch (Exception e) {
            log.error(e.getMessage(),e);
        }
    }

    public static <T> T copyBeanProp(Object source,Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.newInstance();
            copyProperties(source,target);
            return target;
        } catch (Exception e) {
            log.error(e.getMessage(),e);
        }
        return null;
    }

    public static <T> List<T> copyList(List<?> sourceList,Class<T> targetClass) {
        List<T> resultList = new ArrayList<>();
        if (sourceList != null) {
            for (Object source : sourceList) {
                try {
                    T target = copyBeanProp(source,targetClass);
                    if (target != null) {
                        resultList.add(target);
                    }
                } catch (Exception e) {
                    log.error(e.getMessage(),e);
                }
            }
        }
        return resultList;
    }

    public static <S,T> List<T> copyListAndOperator(List<S> sourceList,Class<T> targetClass,IOperator<S,T> operator) {
        List<T> resultList = new ArrayList<>();
        if (sourceList != null) {
            for (S source : sourceList) {
                T target = copyBeanProp(source,targetClass);
                if (target != null) {
                    resultList.add(target);
                    try {
                        if (operator != null) {
                            operator.execute(source,target);
                        }
                    } catch (Exception e) {
                        log.error(e.getMessage(),e);
                    }
                }
            }
        }
        return resultList;
    }

    public interface IOperator<S,T> {
        void execute(S source,T target);
    }
}