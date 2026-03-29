package com.yunxince.intelligentsoul.arrange;

import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.dto.QuestionArrangeDTO;
import com.yunxince.intelligentsoul.entity.dto.QuestionDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class POTStrategy implements IArrangeStrategy {
    @Override
    public List<QuestionArrangeDTO> arrange(List<QuestionPO> questionDTOList) {
        //判断是否符合STIM的要求：只包含S和I开头的问题
        for (QuestionPO questionDTO : questionDTOList) {
            String code = questionDTO.getCode();
            // 校验只包含S和I和数字
            if (!Pattern.matches("^([SI]|Sy)\\d+$", code)) {
                return IArrangeStrategy.SIMPLE_STRATEGY.arrange(questionDTOList);
            }
        }

        List<QuestionArrangeDTO> result = new ArrayList<>();
        // 分离 S 开头和 I 开头的 code
        List<String> sCodes = new ArrayList<>();
        List<String> iCodes = new ArrayList<>();
        List<String> syCodes = new ArrayList<>();
        for (QuestionPO questionDTO : questionDTOList) {
            String code = questionDTO.getCode();
            if (code.startsWith("S")) {
                if (code.startsWith("Sy")){
                    syCodes.add(code);
                }else{
                    sCodes.add(code);
                }
            } else if (code.startsWith("I")) {
                iCodes.add(code);
            }
        }

        // 自定义排序规则，按 S 后面的数字大小排序
        sCodes.sort((s1, s2) -> {
            int num1 = Integer.parseInt(s1.substring(1));
            int num2 = Integer.parseInt(s2.substring(1));
            return Integer.compare(num1, num2);
        });

        iCodes.sort((s1, s2) -> {
            int num1 = Integer.parseInt(s1.substring(1));
            int num2 = Integer.parseInt(s2.substring(1));
            return Integer.compare(num1, num2);
        });

        syCodes.sort((s1, s2) -> {
            int num1 = Integer.parseInt(s1.substring(2));
            int num2 = Integer.parseInt(s2.substring(2));
            return Integer.compare(num1, num2);
        });

        List<String> syFillList = new ArrayList<>(Collections.nCopies(syCodes.size(), "_"));

        // 第一遍编排
        List<String> firstRoundCodes = new ArrayList<>(sCodes);
        firstRoundCodes.addAll(iCodes);
        firstRoundCodes.addAll(syFillList);

        QuestionArrangeDTO firstRound = new QuestionArrangeDTO();
        firstRound.setSelected(1);
        firstRound.setId(SnowflakeIdFactory.SNOW.nextId());
        firstRound.setQuestionCodes(String.join(",", firstRoundCodes));
        firstRound.setSort(0);
        result.add(firstRound);




        // 第二遍和第三遍编排
        for (int i = 2; i <= 5; i++) {
            List<String> roundCodes = new ArrayList<>();
            // S 的位置用 _ 替代
            for (int j = 0; j < sCodes.size(); j++) {
                roundCodes.add("_");
            }
            // 剩余的用 I 随机排列
            Collections.shuffle(iCodes);
            roundCodes.addAll(iCodes);

            if (i == 3) {
                roundCodes.addAll(syCodes);
            }else{
                roundCodes.addAll(syFillList);
            }

            QuestionArrangeDTO round = new QuestionArrangeDTO();
            if (i == 2){
                round.setSelected(2);
            }
            if (i == 3){
                round.setSelected(3);
            }
            if (i == 4 || i == 5) {
                round.setSelected(0);
            }
            round.setId(SnowflakeIdFactory.SNOW.nextId());
            round.setQuestionCodes(String.join(",", roundCodes));
            round.setSort(i - 1);
            result.add(round);
        }
        return result;
    }

    public static void main(String[] args) {
        List<QuestionDTO> questionDTOList = new ArrayList<>();

        // 添加 S 开头的问题
        for (int i = 1; i <= 2; i++) {
            QuestionDTO dto = new QuestionDTO();
            dto.setCode("S" + i);
            questionDTOList.add(dto);
        }

        // 添加 Sy 开头的问题
        for (int i = 1; i <= 2; i++) {
            QuestionDTO dto = new QuestionDTO();
            dto.setCode("Sy" + (2-i));
            questionDTOList.add(dto);
        }

        // 添加 I 开头的问题
        for (int i = 1; i <= 4; i++) {
            QuestionDTO dto = new QuestionDTO();
            dto.setCode("I" + (4-i));
            questionDTOList.add(dto);
        }

      /*  List<QuestionArrangeDTO> arrangeDTOS = new POTStrategy().arrange(questionDTOList);

        // 打印生成的列表以验证内容
        for (QuestionArrangeDTO dto : arrangeDTOS) {
            System.out.println(dto);
        }*/
    }
}
