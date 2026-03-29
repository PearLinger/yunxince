package com.yunxince.intelligentsoul.helper;

import com.yunxince.intelligentsoul.dto.MetadataDTO;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/2/12 23:23
 */
public class SystemHelper {
    public static MetadataDTO localMetadata;

    public static MetadataDTO getLocalMetadata() {
        return localMetadata;
    }

    public static void setLocalMetadata(MetadataDTO localMetadata) {
        SystemHelper.localMetadata = localMetadata;
    }
}
