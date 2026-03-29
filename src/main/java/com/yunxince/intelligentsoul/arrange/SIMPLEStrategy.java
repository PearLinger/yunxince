package com.yunxince.intelligentsoul.arrange;

import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.dto.QuestionArrangeDTO;
import com.yunxince.intelligentsoul.entity.dto.QuestionDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SIMPLEStrategy implements IArrangeStrategy {
    @Override
    public List<QuestionArrangeDTO> arrange(List<QuestionPO> questionDTOList) {

        List<QuestionArrangeDTO> allRounds = new ArrayList<>();
        // 生成五遍编排结果
        for (int i = 1; i <= 5; i++) {
            List<QuestionPO> tempList = new ArrayList<>(questionDTOList);
            Collections.shuffle(tempList);
            QuestionArrangeDTO arrangeDTO = new QuestionArrangeDTO();
            List<String> codes = new ArrayList<>();
            for (QuestionPO dto : tempList) {
               codes.add(dto.getCode());
            }
            if (i == 4 || i == 5){
                arrangeDTO.setSelected(0);
            }
            arrangeDTO.setSelected(1);
            arrangeDTO.setId(SnowflakeIdFactory.SNOW.nextId());
            arrangeDTO.setQuestionCodes(String.join(",", codes));
            arrangeDTO.setSort(i - 1);
            allRounds.add(arrangeDTO);
        }
        return allRounds;
    }
}
