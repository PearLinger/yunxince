package com.yunxince.intelligentsoul.service;


import com.yunxince.intelligentsoul.dto.QuestionVoiceDTO;
import com.yunxince.intelligentsoul.vo.QuestionTextTransferMp3VO;

public interface EmotivoiceService {
    QuestionTextTransferMp3VO getTextTransferMp3(String text,Long questionId,String announcer);

    QuestionTextTransferMp3VO getTextTransferMp3(QuestionVoiceDTO dto);


    QuestionTextTransferMp3VO getTextTransferGenerateMp3(String text,Long id,String announcer);

}
