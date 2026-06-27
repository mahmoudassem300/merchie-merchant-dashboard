package com.merchie.modules.media.web;

import com.merchie.api.MerchantMediaApiDelegate;
import com.merchie.api.model.MediaAsset;
import com.merchie.api.model.MediaListResponse;
import com.merchie.api.model.MediaListResponseData;
import com.merchie.api.model.MediaUploadResponse;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.PageMeta;
import com.merchie.api.model.UpdateMedia200Response;
import com.merchie.api.model.UpdateMediaRequest;
import com.merchie.modules.media.service.MediaService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implements the generated {@link MerchantMediaApiDelegate}, mapping HTTP DTOs
 * to/from {@link MediaService}. Backed by {@code StorageService} for the actual
 * upload/delete of bytes.
 */
@Service
public class MerchantMediaApiDelegateImpl implements MerchantMediaApiDelegate {

    private final MediaService mediaService;

    public MerchantMediaApiDelegateImpl(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @Override
    public ResponseEntity<MediaUploadResponse> uploadMedia(MultipartFile file, String folder, String alt) {
        MediaAsset asset = mediaService.upload(file, folder, alt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MediaUploadResponse().success(true).data(asset));
    }

    @Override
    public ResponseEntity<MediaListResponse> listMedia(Integer page, Integer size, String search,
                                                       String folder, String mimeType) {
        Page<MediaAsset> result = mediaService.list(
                page != null ? page : 0,
                size != null ? size : 20,
                search, folder, mimeType);
        MediaListResponseData data = new MediaListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new MediaListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<UpdateMedia200Response> updateMedia(UUID id, UpdateMediaRequest req) {
        MediaAsset updated = mediaService.update(id, req.getAlt(), req.getFolder());
        return ResponseEntity.ok(new UpdateMedia200Response().success(true).data(updated));
    }

    @Override
    public ResponseEntity<ModelApiResponse> deleteMedia(UUID id) {
        mediaService.delete(id);
        return ResponseEntity.ok(new ModelApiResponse()
                .success(true).message("Media asset deleted").timestamp(OffsetDateTime.now()));
    }

    private PageMeta toPageMeta(Page<?> page) {
        return new PageMeta()
                .totalItems(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious());
    }
}
