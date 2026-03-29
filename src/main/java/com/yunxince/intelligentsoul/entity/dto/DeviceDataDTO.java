package com.yunxince.intelligentsoul.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunxince.intelligentsoul.common.DoubleSerializer;
import lombok.Data;
import org.apache.avro.Schema;

@Data
public class DeviceDataDTO {

    /**
     * 时间ms
     */
    private Long time;

    /**
     * 红外脉搏波
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double ir;
    /**
     * 红外脉搏波
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double red;
    /**
     * 皮电
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double skinCond;
    /**
     * 皮阻
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double skinR;
    /**
     * 皮导
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double skinC;

    /**
     * 皮导
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double updatedSkinC;
    /**
     * 呼吸波
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double resp;
    /**
     * 动作
     */
    @JsonSerialize(using = DoubleSerializer.class)
    private Double move;

    public DeviceDataDTO(Long time, Double ir, Double red, Double skinCond, Double skinR, Double skinC, Double resp, Double move, Double updatedSkinC) {
        this.time = time;
        this.ir = ir;
        this.red = red;
        this.skinCond = skinCond;
        this.skinR = skinR;
        this.skinC = skinC;
        this.resp = resp;
        this.move = move;
        this.updatedSkinC = updatedSkinC;
    }

    public DeviceDataDTO() {
    }

    public static Schema getSchema() {
        String schemaJson = "{\"type\":\"record\",\"name\":\"DeviceData2DTO\",\"fields\":[{\"name\":\"time\",\"type\":[\"null\",\"long\"],\"default\":null},{\"name\":\"ir\",\"type\":[\"null\",\"double\"],\"default\":null},{\"name\":\"red\",\"type\":[\"null\",\"double\"],\"default\":null},{\"name\":\"skinCond\",\"type\":[\"null\",\"double\"],\"default\":null},{\"name\":\"skinR\",\"type\":[\"null\",\"double\"],\"default\":null},{\"name\":\"skinC\",\"type\":[\"null\",\"double\"],\"default\":null},{\"name\":\"resp\",\"type\":[\"null\",\"double\"],\"default\":null},{\"name\":\"move\",\"type\":[\"null\",\"double\"],\"default\":null},{\"name\":\"updatedSkinC\",\"type\":[\"null\",\"double\"],\"default\":null}]}";
        Schema.Parser parser = new Schema.Parser();
        return parser.parse(schemaJson);
    }

}
