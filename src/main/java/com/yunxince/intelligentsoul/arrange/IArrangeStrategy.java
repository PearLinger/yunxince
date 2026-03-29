package com.yunxince.intelligentsoul.arrange;

import com.yunxince.intelligentsoul.entity.dto.QuestionArrangeDTO;
import com.yunxince.intelligentsoul.entity.dto.QuestionDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface IArrangeStrategy {


    /**
     * 问题编排
     *
     * @param questionDTOList 问题列表
     * @return {@link List}<{@link QuestionArrangeDTO}>
     */
    List<QuestionArrangeDTO> arrange(List<QuestionPO> questionDTOList);

    STIMStrategy STIM_STRATEGY = new STIMStrategy();
    POTStrategy POT_STRATEGY = new POTStrategy();
    GKTStrategy GKT_STRATEGY = new GKTStrategy();
    SIMPLEStrategy SIMPLE_STRATEGY = new SIMPLEStrategy();
    CQTStrategy CQT_STRATEGY = new CQTStrategy();

    // 使用双大括号初始化 Map
    Map<String, IArrangeStrategy> map = new HashMap<String, IArrangeStrategy>() {{
        put("STIM", STIM_STRATEGY);
        put("POT", POT_STRATEGY);
        //在中间R重复，三遍选三遍
        put("GKT", GKT_STRATEGY);
        //三遍只选一次
        put("CQT", CQT_STRATEGY);
        put("SIMPLE", SIMPLE_STRATEGY);
    }};


}
