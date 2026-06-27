package com.merchie.modules.media.mapper;

import com.merchie.api.model.MediaAsset;
import com.merchie.modules.media.entity.MediaAssetEntity;
import org.springframework.stereotype.Component;

/**
 * Converts media-asset entities to the generated {@link MediaAsset} API model.
 */
@Component
public class MediaMapper {

    public MediaAsset toAsset(MediaAssetEntity m) {
        return new MediaAsset()
                .id(m.getId())
                .filename(m.getFilename())
                .originalUrl(m.getOriginalUrl())
                .cdnUrl(m.getCdnUrl())
                .variants(m.getVariants())
                .sizeBytes(m.getSizeBytes())
                .mimeType(m.getMimeType())
                .alt(m.getAlt())
                .folder(m.getFolder())
                .createdAt(m.getCreatedAt());
    }
}
