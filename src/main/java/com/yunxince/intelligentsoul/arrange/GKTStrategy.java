package com.yunxince.intelligentsoul.arrange;

import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.dto.QuestionArrangeDTO;
import com.yunxince.intelligentsoul.entity.dto.QuestionDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

//只能有一个R
public class GKTStrategy implements IArrangeStrategy {
    @Override
    public List<QuestionArrangeDTO> arrange(List<QuestionPO> questionDTOList) {
        //判断是否符合STIM的要求：只包含S和I开头的问题
        for (QuestionPO questionDTO : questionDTOList) {
            String code = questionDTO.getCode();
            // 校验只包含S和I和数字
            if (!Pattern.matches("^([SIR]|Sy)\\d+$", code)) {
                return IArrangeStrategy.SIMPLE_STRATEGY.arrange(questionDTOList);
            }
        }

        List<QuestionArrangeDTO> result = new ArrayList<>();
        // 分离 S 开头和 I 开头的 code
        List<String> sCodes = new ArrayList<>();
        List<String> iCodes = new ArrayList<>();
        List<String> syCodes = new ArrayList<>();
        List<String> rCodes = new ArrayList<>();
        List<Integer> rPositions = new ArrayList<>();

        for (int idx = 0; idx < questionDTOList.size(); idx++) {
            QuestionPO question = questionDTOList.get(idx);
            String code = question.getCode();
            if (code.startsWith("S")) {
                if (code.startsWith("Sy")) {
                    syCodes.add(code);
                } else {
                    sCodes.add(code);
                }
            } else if (code.startsWith("I")) {
                iCodes.add(code);
            } else if (code.startsWith("R")) {
                rCodes.add(code);
                rPositions.add(idx);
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

        rCodes.sort((s1, s2) -> {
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
        List<String> sFillList = new ArrayList<>(Collections.nCopies(sCodes.size(), "_"));

        // 第一遍编排：S1,I1,I2,R1,I3,I4,R2,I5,Sy1
        List<String> firstRoundCodes = createBaseList(rPositions, rCodes);
        fillNonRPositions(firstRoundCodes, sCodes, iCodes, syFillList, rPositions);

        QuestionArrangeDTO firstRound = new QuestionArrangeDTO();
        firstRound.setSelected(1);
        firstRound.setId(SnowflakeIdFactory.SNOW.nextId());
        firstRound.setQuestionCodes(String.join(",", firstRoundCodes));
        firstRound.setSort(0);
        result.add(firstRound);

        // 第二遍编排：_,I5,I6,I3,R1,I2,I4,R2,I1,_,_
        List<String> secondRoundCodes = createBaseList(rPositions, rCodes);
        Collections.shuffle(iCodes);
        fillNonRPositions(secondRoundCodes, sFillList, iCodes, syFillList, rPositions);

        QuestionArrangeDTO secondRound = new QuestionArrangeDTO();
        secondRound.setSelected(2);
        secondRound.setId(SnowflakeIdFactory.SNOW.nextId());
        secondRound.setQuestionCodes(String.join(",", secondRoundCodes));
        secondRound.setSort(1);
        result.add(secondRound);

        // 第三遍编排：_,I2,I5,I4,R1,I1,I3,R2,I6,Sy1
        List<String> thirdRoundCodes = createBaseList(rPositions, rCodes);
        Collections.shuffle(iCodes);
        fillNonRPositions(thirdRoundCodes, sFillList, iCodes, syCodes, rPositions);

        QuestionArrangeDTO thirdRound = new QuestionArrangeDTO();
        thirdRound.setSelected(3);
        thirdRound.setId(SnowflakeIdFactory.SNOW.nextId());
        thirdRound.setQuestionCodes(String.join(",", thirdRoundCodes));
        thirdRound.setSort(2);
        result.add(thirdRound);

        return result;
    }

    /**
     * 创建基础列表，只包含R和占位符
     */
    private static List<String> createBaseList(List<Integer> rPositions, List<String> rCodes) {
        // 计算最大位置
        int maxSize = 0;
        for (int pos : rPositions) {
            if (pos > maxSize) {
                maxSize = pos;
            }
        }

        // 创建列表，初始填充为占位符
        List<String> codes = new ArrayList<>();
        for (int i = 0; i <= maxSize; i++) {
            codes.add("_");
        }

        // 插入R
        for (int i = 0; i < rCodes.size(); i++) {
            if (i < rPositions.size()) {
                int pos = rPositions.get(i);
                if (pos < codes.size()) {
                    codes.set(pos, rCodes.get(i));
                } else {
                    // 如果R的位置超出范围，扩展列表
                    while (codes.size() <= pos) {
                        codes.add("_");
                    }
                    codes.set(pos, rCodes.get(i));
                }
            }
        }

        return codes;
    }

    /**
     * 填充非R位置的元素
     */
    private static void fillNonRPositions(List<String> codes, List<String> sList, List<String> iList, List<String> syList, List<Integer> rPositions) {
        int index = 0;

        // 填充S类型
        for (String sCode : sList) {
            // 跳过R的位置
            while (index < codes.size() && rPositions.contains(index)) {
                index++;
            }

            // 如果需要扩展列表
            while (index >= codes.size()) {
                codes.add("_");
            }

            codes.set(index, sCode);
            index++;
        }

        // 填充I类型
        for (String iCode : iList) {
            // 跳过R的位置
            while (index < codes.size() && rPositions.contains(index)) {
                index++;
            }

            // 如果需要扩展列表
            while (index >= codes.size()) {
                codes.add("_");
            }

            codes.set(index, iCode);
            index++;
        }

        // 填充Sy类型
        for (String syCode : syList) {
            // 跳过R的位置
            while (index < codes.size() && rPositions.contains(index)) {
                index++;
            }

            // 如果需要扩展列表
            while (index >= codes.size()) {
                codes.add("_");
            }

            codes.set(index, syCode);
            index++;
        }
    }

    public static void main(String[] args) {
        // 创建测试用例
        List<QuestionPO> questionPOList = new ArrayList<>();

        // 添加测试数据，按照指定顺序
        String[] codes = {"S1", "I1", "I2", "R1", "I3", "I4", "R2", "I5", "Sy1","Sy2"};
        int i = 0;
        for (String code : codes) {
            QuestionPO po = new QuestionPO();
            po.setCode(code);
            po.setSort(i++);
            questionPOList.add(po);
        }

        // 执行编排策略
        GKTStrategy strategy = new GKTStrategy();
        List<QuestionArrangeDTO> result = strategy.arrange(questionPOList);

        // 输出结果
        System.out.println("编排结果:");
        for (QuestionArrangeDTO dto : result) {
            System.out.println("第" + (dto.getSort() + 1) + "遍 (selected=" + dto.getSelected() + "): " + dto.getQuestionCodes());
        }

        // 验证结果
        System.out.println("\n验证:");
        System.out.println("S类问题: S1");
        System.out.println("I类问题: I1, I2, I3, I4, I5");
        System.out.println("Sy类问题: Sy1");
        System.out.println("R类问题: R1 (位置在原始列表索引3), R2 (位置在原始列表索引6)");
    }
}
