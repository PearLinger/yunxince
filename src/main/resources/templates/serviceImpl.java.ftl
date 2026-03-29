package ${package.ServiceImpl};

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import ${package.Entity}.${entity};
import ${package.Mapper}.${table.mapperName};
import ${package.Service}.${table.serviceName};
import ${dtoPackage}.${entity}DTO;
import ${voPackage}.${entity}VO;
import ${queryPackage}.${entity}Query;
import ${superServiceImplClassPackage};
import com.yunxince.intelligentsoul.common.PageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import cn.hutool.core.util.StrUtil;
import java.util.List;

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

	@Override
    public PageDTO<${entity}VO> queryPage(PageDTO<${entity}Query> pageDTO) {
        Page<${entity}> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<${entity}> lqw = getWrapper(pageDTO.getSearch());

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
    public ${entity}VO getBy${keyPropertyName?cap_first}(Long ${keyPropertyName?uncap_first}){
        if (ObjectUtil.isNull(${keyPropertyName?uncap_first})){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        ${entity}VO result = null;
        ${entity} record = super.getById(${keyPropertyName?uncap_first});
        if(record != null){
            result = new ${entity}VO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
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
        if(ObjectUtil.isNull(dto.get${keyPropertyName?cap_first}())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        ${entity} record = new ${entity}();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(${entity}DTO dto){
    }

    @Override
    public Boolean removeBy${keyPropertyName?cap_first}(Long ${keyPropertyName?uncap_first}){
        if (ObjectUtil.isNull(${keyPropertyName?uncap_first})){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(${keyPropertyName?uncap_first});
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
