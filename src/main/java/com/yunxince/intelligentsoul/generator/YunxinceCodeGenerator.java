package com.yunxince.intelligentsoul.generator;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.fill.Column;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class YunxinceCodeGenerator {

    private static String[] tableNames = new String[]{"ai_transfer_rules"};

    private String databaseName = "yunxince";
    private String moduleName = "intelligentsoul";//模块名

    private String url = "jdbc:postgresql://127.0.0.1:6593/"+databaseName+"?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai";
    private String userName = "postgres";
    private String password = "eiohasdkjhaj223";

    private String author = "yangyi";//作者
    private String outPutDir = System.getProperty("user.dir");
    private String classDir = outPutDir + "/src/main/java";//class目录
    private String mapperDir = outPutDir + "/src/main/resources/mapper";//mapper文件目录

    private String rootPackage = "com.yunxince";//根包目录


    private void execute(String tableName) {
//        FastAutoGenerator.create(new DataSourceConfig.Builder("jdbc:mysql://127.0.0.1:3306/mybatis-plus","root","123456")
//                .dbQuery(new MySqlQuery())
//                .schema("mybatis-plus")
//                .typeConvert(new MySqlTypeConvert())
//                .keyWordsHandler(new MySqlKeyWordsHandler()));
        FastAutoGenerator.create(url, userName, password)
                .globalConfig(builder -> {
                    builder.author(author) // 设置作者
                            .disableOpenDir()//不打开文件夹
                            .dateType(DateType.ONLY_DATE)//全局日期使用util下Date
                            .outputDir(classDir); // 指定输出目录
                }).packageConfig(builder -> {
                    builder.parent(rootPackage) // 设置父包名
                            .moduleName(moduleName) // 设置父包模块名
                            .pathInfo(Collections.singletonMap(OutputFile.xml, mapperDir)) // 设置mapperXml生成路径
                    ;
                }).templateConfig(builder -> {
                        builder.service("/templates/service.java")
                                .serviceImpl("/templates/serviceImpl.java");
                }).injectionConfig(consumer -> {
                    //自定义参数
                    Map<String, Object> customMap = new HashMap<>();
                    String basePackage = rootPackage+"."+moduleName;
                    customMap.put("dtoPackage",basePackage+".dto");
                    customMap.put("voPackage",basePackage+".vo");
                    customMap.put("queryPackage",basePackage+".query");
                    customMap.put("module",moduleName);
                    consumer.customMap(customMap);

                    // 自定义模板
                    Map<String, String> customFile = new HashMap<>();
                    customFile.put("DTO.java", "/templates/entityDTO.java.ftl");
                    customFile.put("VO.java", "/templates/entityVO.java.ftl");
                    customFile.put("Query.java", "/templates/entityQuery.java.ftl");
                    consumer.customFile(customFile);
                }).strategyConfig(builder -> {
                    builder.addInclude(tableName) // 设置需要生成的表名
                            .entityBuilder()
                            .fileOverride()
                            .enableLombok()
                            .enableActiveRecord()
                            .logicDeleteColumnName("deleted")
                            .addTableFills(new Column("create_user_id", FieldFill.INSERT))
                            .addTableFills(new Column("update_user_id", FieldFill.UPDATE))
                            .addTableFills(new Column("create_time", FieldFill.INSERT))
                            .addTableFills(new Column("update_time", FieldFill.UPDATE))
                            .addTableFills(new Column("uid", FieldFill.INSERT))
                            .idType(IdType.ASSIGN_UUID)
                            .build()
                            .serviceBuilder()
                            .formatServiceFileName("%sService")
                            .build()
                            .mapperBuilder()
                            .controllerBuilder()
                            .enableRestStyle()
                    ;
                }).templateEngine(new EnhanceFreemarkerTemplateEngine()) // 使用Freemarker引擎模板，默认的是Velocity引擎模板
                .execute();
    }

    public static void main(String[] args) {
        YunxinceCodeGenerator generator = new YunxinceCodeGenerator();
        for (String tableName : tableNames) {
            generator.execute(tableName);
        }
    }
}
