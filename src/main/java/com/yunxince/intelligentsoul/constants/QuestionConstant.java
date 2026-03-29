package com.yunxince.intelligentsoul.constants;

import java.util.*;

public interface QuestionConstant {


    /**
     * 系统内置问题模板
     */
    Integer SYSTEM_QUESTION_TEMPLATE = 0;

    /**
     * 用户自定义模板
     */
    Integer USER_CUSTOM_QUESTION_TEMPLATE = 1;


    /**
     * 拷贝问题模板
     */
    Integer ASSESSMENT_QUESTION_TEMPLATE = 2;


    /**
     * 测评封存模板
     */
    Integer COPY_QUESTION_TEMPLATE = 3;

    /**
     * 模板类型包含题目类型
     */
    List<String> STIM = new ArrayList<>(Arrays.asList("S", "I"));


    /**
     * 模板类型包含题目类型
     */
    List<String> POT = new ArrayList<>(Arrays.asList("S", "I","Sy"));


    /**
     * 模板类型包含题目类型
     */
    List<String> GKT = new ArrayList<>(Arrays.asList("S", "I","R","Sy"));


    /**
     * 模板类型包含题目类型
     */
    List<String> CQT = new ArrayList<>(Arrays.asList("S","I","Sr","C","Sy","R"));

    Map<String, List<String>> QUESTION_TYPE_MAP = new HashMap<String, List<String>>(){{
        put("STIM", STIM);
        put("POT", POT);
        put("GKT", GKT);
        put("CQT", CQT);
    }};

}
