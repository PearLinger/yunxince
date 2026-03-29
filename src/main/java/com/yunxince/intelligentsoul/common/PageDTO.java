package com.yunxince.intelligentsoul.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Data
public class PageDTO<T> implements IPage<T> {

    /**
     * 总数
     */
    private Long total;

    /**
     * 每页显示条数，具体接口默认值不同5-10之间
     */
    private Long size;

    /**
     * 当前页，默认1
     */
    private Long current;


    /**
     * 搜索条件， 非PO 需要toIPage转换成PO
     */
    private T search;


    /**
     * 排序字段信息
     */
    protected List<OrderItem> orders;



    /**
     * 返回数据，入参不用看此项！！！
     */
    private List<T> records;

    /**
     * 清空原来orders添加新的
     *
     * @param orderItems
     */
    public void clearOrderAndAdd(OrderItem... orderItems) {
        if (orders == null) {
            orders = new ArrayList<>(2);
        } else {
            orders.clear();
        }
        Collections.addAll(orders, orderItems);
    }

    @Override
    public List<OrderItem> orders() {
        return orders;
    }

    @Override
    public List<T> getRecords() {
        return records;
    }

    @Override
    public IPage<T> setRecords(List<T> records) {
        this.records = records;
        return this;
    }

    @Override
    public long getTotal() {
        return this.total == null ? 0 : this.total;
    }

    @Override
    public IPage<T> setTotal(long total) {
        this.total = total;
        return this;
    }

    @Override
    public long getSize() {
        return this.size == null ? 10 : this.size;
    }

    @Override
    public IPage<T> setSize(long size) {
        this.size = size;
        return this;
    }

    @Override
    public long getCurrent() {
        return this.current == null ? 1 : this.current;
    }

    @Override
    public IPage<T> setCurrent(long current) {
        this.current = current;
        return this;
    }

    public static <T, R> PageDTO<R> toIPage(PageDTO<T> oldPage, Class<R> poClass) {
        PageDTO<R> pageResult = new PageDTO<>();
        pageResult.setSize(oldPage.getSize());
        pageResult.setCurrent(oldPage.getCurrent());
        pageResult.orders = oldPage.orders;
        return pageResult;
    }


    /**
     * 转换分页
     *
     * @param oldPage
     * @param convert
     * @return {@link PageDTO}<{@link R}>
     */
    public static <T, R> PageDTO<R> pageResult(PageDTO<T> oldPage, Function<T, R> convert) {
        List<T> oldList = Optional.ofNullable(oldPage.getRecords()).orElse(Collections.emptyList());
        List<R> newList = new ArrayList<>(oldList.size());
        for (T oldItem : oldList) {
            newList.add(convert.apply(oldItem));
        }
        PageDTO<R> pageResult = new PageDTO<>();
        pageResult.setTotal(oldPage.getTotal());
        pageResult.setSize(oldPage.getSize());
        pageResult.setCurrent(oldPage.getCurrent());
        pageResult.setRecords(newList);
        return pageResult;
    }

    public static <R> PageDTO<R> pageResult(List<R> data, Long total, Long current, Long size) {
        PageDTO<R> pageResult = new PageDTO<>();
        pageResult.setTotal(total);
        pageResult.setSize(size);
        pageResult.setCurrent(current);
        pageResult.setRecords(data);
        return pageResult;
    }
}
