package com.yunxince.intelligentsoul.arrange;

import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.dto.QuestionArrangeDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// todo "I","Sr","C","Sy","R”，s1
public class CQTStrategy implements IArrangeStrategy {
    @Override
    public List<QuestionArrangeDTO> arrange(List<QuestionPO> questionDTOList) {
        List<QuestionArrangeDTO> result = new ArrayList<>();
        questionDTOList.sort(Comparator.comparingInt(QuestionPO::getSort));
        List<String> r = questionDTOList.stream().map(QuestionPO::getCode).collect(Collectors.toList());

        // 第二遍和第三遍编排
        for (int i = 1; i <= 3; i++) {
            QuestionArrangeDTO round = new QuestionArrangeDTO();

            if (i==1) {
                round.setSelected(1);
            }else{
                round.setSelected(0);
            }
            round.setId(SnowflakeIdFactory.SNOW.nextId());
            if (i == 1){
                round.setQuestionCodes(String.join(",", r));
            }else if (i == 2){
                round.setQuestionCodes(String.join(",", r));
            }else {
                round.setQuestionCodes(String.join(",", r));
            }
            round.setSort(i - 1);
            result.add(round);
        }

        return result;
    }
}