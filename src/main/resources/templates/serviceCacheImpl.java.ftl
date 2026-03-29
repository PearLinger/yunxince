package ${package.ServiceImpl};

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rinoiot.base.exception.BaseException;
import com.rinoiot.base.model.CommonErrorCodes;
import ${package.Entity}.${entity};
import ${package.Mapper}.${table.mapperName};
import ${package.Service}.${table.serviceName};
import ${dtoPackage}.${entity}DTO;
import ${voPackage}.${entity}VO;
import ${queryPackage}.${entity}Query;
import ${superServiceImplClassPackage};
import com.rinoiot.base.model.QueryPageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import com.rinoiot.mybatisplus.utils.PageUtil;
import com.rinoiot.core.utils.BeanUtil;
import cn.hutool.core.util.StrUtil;
import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

<#list table.fields as field>
<#if field.keyFlag>
    <#assign keyPropertyName="${field.propertyName}"/>
</#if>
</#list>

/**
 * <p>
 * ${table.comment!} 服务实现类
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Slf4j
@Service
@RequiredArgsConstructor
<#if kotlin>
open class ${table.serviceImplName} : ${superServiceImplClass}<${table.mapperName}, ${entity}>(), ${table.serviceName} {

}
<#else>
public class ${table.serviceImplName} extends ${superServiceImplClass}<${table.mapperName}, ${entity}> implements ${table.serviceName} {

    private final RedisTemplate redisTemplate;

    @Resource(name = "redisTemplate")
    private ValueOperations<String,${entity}VO> ${entity?uncap_first}Operations;

	@Override
    public Page<${entity}VO> queryPage(QueryPageDTO<${entity}Query> pageDTO) {
        Page<${entity}> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<${entity}> lqw = getWrapper(pageDTO.getQueryCondition());

        page = this.page(page,lqw);
        return PageUtil.build(page, ${entity}VO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<${entity}VO> queryList(${entity}Query query) {
        LambdaQueryWrapper<${entity}> lqw = getWrapper(query);
        List<${entity}> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,${entity}VO.class,(source, target) -> setOther(target));
    }

    private void setOther(${entity}VO target) {
    }

    @Override
    public ${entity}VO getBy${keyPropertyName?cap_first}(String ${keyPropertyName?uncap_first}){
        if (StrUtil.isEmpty(${keyPropertyName?uncap_first})){
            throw new BaseException(CommonErrorCodes.MISS_PARAMS);
        }
        ${entity}VO result = null;
        ${entity} record = this.getById(${keyPropertyName?uncap_first});
        if(record != null){
            result = new ${entity}VO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public ${entity}VO getCacheBy${keyPropertyName?cap_first}(String ${keyPropertyName?uncap_first}){
        if (StrUtil.isEmpty(${keyPropertyName?uncap_first})){
            throw new BaseException(CommonErrorCodes.MISS_PARAMS);
        }
        String key = getKey(${keyPropertyName?uncap_first});
        ${entity}VO result = ${entity?uncap_first}Operations.get(key);
        if(result == null){
            result = getBy${keyPropertyName?cap_first}(${keyPropertyName?uncap_first});
            if(result != null){
                ${entity?uncap_first}Operations.set(key,result,1, TimeUnit.HOURS);
            }
        }
        return result;
    }

    private String getKey(String ${keyPropertyName?uncap_first}){
        return "${entity?replace("([a-z])([A-Z]+)","$1_$2","r")?lower_case}:"+${keyPropertyName?uncap_first};
    }

    private void delCache(String ${keyPropertyName?uncap_first}){
        redisTemplate.delete(getKey(${keyPropertyName?uncap_first}));
    }

    @Override
    public Boolean add(${entity}DTO dto){
        valParams(dto);
        ${entity} record = new ${entity}();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateBy${keyPropertyName?cap_first}(${entity}DTO dto){
        if(StrUtil.isEmpty(dto.get${keyPropertyName?cap_first}())){
            throw new BaseException(CommonErrorCodes.MISS_PARAMS);
        }
        valParams(dto);
        ${entity} record = new ${entity}();
        BeanUtil.copyProperties(dto,record);
        Boolean bool = this.updateById(record);
        if(bool){
            this.delCache(dto.get${keyPropertyName?cap_first}());
        }
        return bool;
    }

    private void valParams(${entity}DTO dto){
    }

    @Override
    public Boolean removeBy${keyPropertyName?cap_first}(String ${keyPropertyName?uncap_first}){
        if (StrUtil.isEmpty(${keyPropertyName?uncap_first})){
            throw new BaseException(CommonErrorCodes.MISS_PARAMS);
        }
        Boolean bool = this.removeById(${keyPropertyName?uncap_first});
        if(bool){
            this.delCache(${keyPropertyName?uncap_first});
        }
        return bool;
    }

    private LambdaQueryWrapper<${entity}> getWrapper(${entity}Query query) {
        LambdaQueryWrapper<${entity}> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            <#list table.fields as field>
            <#if field.propertyType == 'String'>
            if(StrUtil.isNotEmpty(query.get${field.propertyName?cap_first}())){
                lqw.eq(${entity}::get${field.propertyName?cap_first}, query.get${field.propertyName?cap_first}());
            }
            </#if>
            <#if field.propertyType != 'String'>
            if(query.get${field.propertyName?cap_first}() != null){
                lqw.eq(${entity}::get${field.propertyName?cap_first}, query.get${field.propertyName?cap_first}());
            }
            </#if>
            </#list>
        }
        lqw.orderByDesc(${entity}::get${keyPropertyName?cap_first});
        return lqw;
    }
}
</#if>
