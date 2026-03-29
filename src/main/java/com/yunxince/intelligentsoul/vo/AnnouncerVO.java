package com.yunxince.intelligentsoul.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/5/11 10:57
 */
@Data
public class AnnouncerVO {
    private String name;
    private String id;
    private Integer rank;


    public static List<AnnouncerVO> announcerVOS(){
        List<AnnouncerVO> ret = new ArrayList<>();
        AnnouncerVO youngMan = new AnnouncerVO();
        youngMan.setName("男青年");
        youngMan.setId("1034");
        youngMan.setRank(1);
        ret.add(youngMan);
        AnnouncerVO youngWoman = new AnnouncerVO();
        youngWoman.setName("女青年");
        youngWoman.setId("1069");
        youngWoman.setRank(3);
        ret.add(youngWoman);
        AnnouncerVO middleMan = new AnnouncerVO();
        middleMan.setName("男中年");
        middleMan.setId("1028");
        middleMan.setRank(2);
        ret.add(middleMan);
        AnnouncerVO middleWoman = new AnnouncerVO();
        middleWoman.setName("女中年");
        middleWoman.setId("8051");
        middleWoman.setRank(4);
        ret.add(middleWoman);
        return ret;
    }
}
