package com.merchie.modules.media.service;

import com.merchie.api.model.MediaAsset;
import com.merchie.common.error.BusinessException;
import com.merchie.modules.media.entity.MediaAssetEntity;
import com.merchie.modules.media.mapper.MediaMapper;
import com.merchie.modules.media.repository.MediaAssetRepository;
import com.merchie.storage.StorageService;
import com.merchie.storage.StoredFile;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Media-library business logic: stores uploads via {@link StorageService} and tracks
 * them as {@link MediaAssetEntity} rows in the current tenant's database. Thumbnail
 * variants are not generated yet (MVP), so {@code variants} stays empty.
 */
@Service
public class MediaService {

    private final MediaAssetRepository assets;
    private final MediaMapper mapper;
    private final StorageService storage;

    public MediaService(MediaAssetRepository assets, MediaMapper mapper, StorageService storage) {
        this.assets = assets;
        this.mapper = mapper;
        this.storage = storage;
    }

    @Transactional
    public MediaAsset upload(MultipartFile file, String folder, String alt) {
        String targetFolder = (folder != null && !folder.isBlank()) ? folder.trim() : "general";
        StoredFile stored = storage.store(file, targetFolder);
        MediaAssetEntity asset = new MediaAssetEntity();
        asset.setFilename(stored.filename());
        asset.setStorageKey(stored.key());
        asset.setOriginalUrl(stored.url());
        asset.setCdnUrl(stored.url());
        asset.setSizeBytes(stored.sizeBytes());
        asset.setMimeType(stored.contentType());
        asset.setAlt(alt);
        asset.setFolder(targetFolder);
        assets.saveAndFlush(asset);
        return mapper.toAsset(asset);
    }

    @Transactional(readOnly = true)
    public Page<MediaAsset> list(int page, int size, String search, String folder, String mimeType) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        String searchValue = (search != null && !search.isBlank()) ? search.trim().toLowerCase() : null;
        Specification<MediaAssetEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (folder != null && !folder.isBlank()) {
                predicates.add(cb.equal(root.get("folder"), folder));
            }
            if (mimeType != null && !mimeType.isBlank()) {
                predicates.add(cb.equal(root.get("mimeType"), mimeType));
            }
            if (searchValue != null) {
                String like = "%" + searchValue + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(cb.coalesce(root.get("filename"), "")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("alt"), "")), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return assets.findAll(spec, pageable).map(mapper::toAsset);
    }

    @Transactional
    public MediaAsset update(UUID id, String alt, String folder) {
        MediaAssetEntity asset = find(id);
        if (alt != null) {
            asset.setAlt(alt);
        }
        if (folder != null && !folder.isBlank()) {
            asset.setFolder(folder);
        }
        return mapper.toAsset(asset);
    }

    @Transactional
    public void delete(UUID id) {
        MediaAssetEntity asset = find(id);
        storage.delete(asset.getStorageKey());
        assets.delete(asset);
    }

    private MediaAssetEntity find(UUID id) {
        return assets.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Media asset not found: " + id));
    }
}
