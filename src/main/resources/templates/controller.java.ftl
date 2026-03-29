package ${package.Controller};

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.common.PageDTO;
import ${package.Service}.${entity}Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RequestMapping;
<#if restControllerStyle>
import org.springframework.web.bind.annotation.RestController;
<#else>
import org.springframework.stereotype.Controller;
</#if>
<#if superControllerClassPackage??>
import ${superControllerClassPackage};
</#if>
import ${dtoPackage}.${entity}DTO;
import ${voPackage}.${entity}VO;
import ${queryPackage}.${entity}Query;

<#list table.fields as field>
    <#if field.keyFlag>
        <#assign keyPropertyName="${field.propertyName}"/>
    </#if>
</#list>

/**
* <p>
* ${table.comment!} 前端控制器
* </p>
*
* @author ${author}
* @since ${date}
*/
<#if restControllerStyle>
@RestController
<#else>
@Controller
</#if>
@RequiredArgsConstructor
@RequestMapping("/v1<#if package.ModuleName?? && package.ModuleName != "">/${package.ModuleName}</#if>/<#if controllerMappingHyphenStyle>${controllerMappingHyphen}<#else>${entity?replace("([a-z])([A-Z]+)","$1/$2","r")?lower_case}</#if>")
<#if kotlin>
class ${table.controllerName}<#if superControllerClass??> : ${superControllerClass}()</#if>
<#else>
<#if superControllerClass??>
public class ${table.controllerName} extends ${superControllerClass} {
<#else>
public class ${table.controllerName} {
</#if>

    private final ${entity}Service ${entity?uncap_first}Service;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<${entity}VO>> queryPage(@RequestBody PageDTO<${entity}Query> pageDTO) {
        PageDTO<${entity}VO> page = ${entity?uncap_first}Service.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据${entity?uncap_first}Id查询
     */
    @PostMapping(value = "/getBy${keyPropertyName?cap_first}")
    public R<${entity}VO> getBy${keyPropertyName?cap_first}(@RequestParam Long ${keyPropertyName?uncap_first}) {
        ${entity}VO result = ${entity?uncap_first}Service.getBy${keyPropertyName?cap_first}(${keyPropertyName?uncap_first});
        return R.success(result);
    }

    /**
     * 新增
     */
    @PostMapping(value = "/add")
<#--    @Log(key="${module}_${entity?replace("([a-z])([A-Z]+)","$1_$2","r")?lower_case}_add",title = "新增${table.comment!}", operatorType = LogOperTypeEnum.SAVE)-->
    public R<Boolean> add(@RequestBody ${entity}DTO dto) {
        return R.success(${entity?uncap_first}Service.add(dto));
    }

    /**
     * 修改
     */
    @PostMapping(value = "/updateBy${keyPropertyName?cap_first}")
<#--    @Log(key="${module}_${entity?replace("([a-z])([A-Z]+)","$1_$2","r")?lower_case}_edit",title = "修改${table.comment!}", operatorType = LogOperTypeEnum.EDIT)-->
    public R<Boolean> updateBy${keyPropertyName?cap_first}(@RequestBody ${entity}DTO dto) {
        return R.success(${entity?uncap_first}Service.updateBy${keyPropertyName?cap_first}(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeBy${keyPropertyName?cap_first}")
<#--    @Log(key="${module}_${entity?replace("([a-z])([A-Z]+)","$1_$2","r")?lower_case}_remove",title = "删除${table.comment!}", operatorType = LogOperTypeEnum.DELETE)-->
    public R<Boolean> removeBy${keyPropertyName?cap_first}(@RequestParam Long ${keyPropertyName?uncap_first}) {
        return R.success(${entity?uncap_first}Service.removeBy${keyPropertyName?cap_first}(${keyPropertyName?uncap_first}));
    }


}
</#if>
