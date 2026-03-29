package com.yunxince.intelligentsoul.entity.dto;


import lombok.Data;

import java.util.List;

@Data
public class PeakValleyDTO {

    List<Integer> respValleys;
    List<Integer> respPeaks;
    List<Integer> skinRValleys;
    List<Integer> skinRPeaks;
    List<Integer> skinCondValleys ;
    List<Integer> skinCondPeaks;
    List<Integer> skinTempValleys;
    List<Integer> skinTempPeaks ;
    List<Integer> moveValleys;
    List<Integer> movePeaks ;
    List<Integer> redValleys ;
    List<Integer> redPeaks ;
    List<Integer> irValleys;
    List<Integer> irPeaks ;

}
