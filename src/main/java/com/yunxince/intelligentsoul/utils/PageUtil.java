package com.yunxince.intelligentsoul.utils;

import cn.hutool.core.util.ReflectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.PageDTO;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/10 11:52
 */
public class PageUtil {

    public static <E,T> Page<T> build(Page<E> page,Class<T> clazz) {
        Page<T> pageVo = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        pageVo.setRecords(BeanUtil.copyList(page.getRecords(),clazz));
        return pageVo;
    }

    public static <E,T> PageDTO<T> build(Page<E> page, Class<T> clazz, BeanUtil.IOperator<E, T> inter) {
        PageDTO<T> pageVo = new PageDTO<>();
        pageVo.setCurrent(page.getCurrent());
        pageVo.setSize(page.getSize());
        pageVo.setTotal(page.getTotal());
        pageVo.setRecords(BeanUtil.copyListAndOperator(page.getRecords(),clazz,inter));
        return pageVo;
    }

    public static Page query(PageDTO query) {
        Page page = new Page<>(query.getCurrent(), query.getSize());
//		if(StrUtil.isNotEmpty(query.getOrderByColumn()) && query.getAsc() != null){
//			page.orders().add(new OrderItem(query.getOrderByColumn(), query.getAsc()));
//		}
        return page;
    }

    public static <S,T> PageDTO<T> build(PageDTO<S> query, Class<T> clazz){
        PageDTO result = new PageDTO();
        result.setCurrent(query.getCurrent());
        result.setSize(query.getSize());
//		result.setAsc(query.getAsc());
//		result.setOrderByColumn(query.getOrderByColumn());

        S sourceCondition = query.getSearch();
        if(sourceCondition != null){
            T condition = ReflectUtil.newInstance(clazz);
            cn.hutool.core.bean.BeanUtil.copyProperties(sourceCondition,condition);
            result.setSearch(condition);
        }
        return result;
    }
}
