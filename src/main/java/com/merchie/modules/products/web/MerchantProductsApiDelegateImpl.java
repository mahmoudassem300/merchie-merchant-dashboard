package com.merchie.modules.products.web;

import com.merchie.api.MerchantProductsApiDelegate;
import com.merchie.api.model.AddProductVariant201Response;
import com.merchie.api.model.CreateProductRequest;
import com.merchie.api.model.CreateVariantRequest;
import com.merchie.api.model.UpdateVariantRequest;
import com.merchie.api.model.GenerateDescriptionRequest;
import com.merchie.api.model.GenerateDescriptionResponse;
import com.merchie.api.model.GenerateDescriptionResponseData;
import com.merchie.api.model.ImportProducts202Response;
import com.merchie.api.model.ImportProducts202ResponseData;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.PageMeta;
import com.merchie.api.model.ProductBulkActionRequest;
import com.merchie.api.model.ProductDetailResponse;
import com.merchie.api.model.ProductListResponse;
import com.merchie.api.model.ProductImage;
import com.merchie.api.model.ProductListResponseData;
import com.merchie.api.model.ProductResponse;
import com.merchie.api.model.ProductStatus;
import com.merchie.api.model.ProductSummary;
import com.merchie.api.model.ReorderImagesRequest;
import com.merchie.api.model.UpdateProductRequest;
import com.merchie.api.model.UploadProductImage201Response;
import com.merchie.csv.CsvSupport;
import com.merchie.modules.products.service.ProductService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implements the generated {@link MerchantProductsApiDelegate} for the MVP product
 * endpoints, mapping HTTP DTOs to/from {@link ProductService}. Image upload, AI
 * description, and CSV import/export are intentionally not overridden — they keep
 * the generated {@code 501 Not Implemented} default until their infra services land.
 */
@Service
public class MerchantProductsApiDelegateImpl implements MerchantProductsApiDelegate {

    private final ProductService productService;

    public MerchantProductsApiDelegateImpl(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public ResponseEntity<ProductListResponse> listProducts(Integer page, Integer size, String search,
                                                            String sortBy, String sortDir,
                                                            ProductStatus status, UUID collectionId) {
        Page<ProductSummary> result = productService.list(
                page != null ? page : 0,
                size != null ? size : 20,
                search, sortBy, sortDir, status, collectionId);
        ProductListResponseData data = new ProductListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new ProductListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<ProductResponse> createProduct(CreateProductRequest createProductRequest) {
        ProductSummary created = productService.create(createProductRequest);
        ProductResponse body = new ProductResponse().success(true).message("Product created").data(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Override
    public ResponseEntity<ProductDetailResponse> getProductById(UUID id) {
        return ResponseEntity.ok(new ProductDetailResponse().success(true).data(productService.get(id)));
    }

    @Override
    public ResponseEntity<ProductResponse> updateProduct(UUID id, UpdateProductRequest updateProductRequest) {
        ProductSummary updated = productService.update(id, updateProductRequest);
        return ResponseEntity.ok(new ProductResponse().success(true).message("Product updated").data(updated));
    }

    @Override
    public ResponseEntity<ModelApiResponse> deleteProduct(UUID id) {
        productService.archive(id);
        return ResponseEntity.ok(ok("Product archived"));
    }

    @Override
    public ResponseEntity<ModelApiResponse> bulkProductAction(ProductBulkActionRequest productBulkActionRequest) {
        int affected = productService.bulk(productBulkActionRequest);
        return ResponseEntity.ok(ok(affected + " product(s) updated"));
    }

    @Override
    public ResponseEntity<AddProductVariant201Response> addProductVariant(UUID id, CreateVariantRequest req) {
        AddProductVariant201Response body = new AddProductVariant201Response()
                .success(true).data(productService.addVariant(id, req));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Override
    public ResponseEntity<AddProductVariant201Response> updateProductVariant(UUID id, UUID variantId,
                                                                            UpdateVariantRequest req) {
        AddProductVariant201Response body = new AddProductVariant201Response()
                .success(true).data(productService.updateVariant(id, variantId, req));
        return ResponseEntity.ok(body);
    }

    @Override
    public ResponseEntity<ModelApiResponse> deleteProductVariant(UUID id, UUID variantId) {
        productService.deleteVariant(id, variantId);
        return ResponseEntity.ok(ok("Variant deleted"));
    }

    @Override
    public ResponseEntity<UploadProductImage201Response> uploadProductImage(UUID id, MultipartFile file, String alt) {
        ProductImage image = productService.addImage(id, file, alt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UploadProductImage201Response().success(true).data(image));
    }

    @Override
    public ResponseEntity<ModelApiResponse> deleteProductImage(UUID id, UUID imageId) {
        productService.deleteImage(id, imageId);
        return ResponseEntity.ok(ok("Image removed"));
    }

    @Override
    public ResponseEntity<ModelApiResponse> reorderProductImages(UUID id, ReorderImagesRequest req) {
        productService.reorderImages(id, req.getImageIds());
        return ResponseEntity.ok(ok("Images reordered"));
    }

    @Override
    public ResponseEntity<GenerateDescriptionResponse> generateProductDescription(UUID id,
                                                                                  GenerateDescriptionRequest req) {
        String language = req.getLanguage() != null ? req.getLanguage().getValue() : "en";
        String description = productService.generateDescription(id, language);
        GenerateDescriptionResponseData data = new GenerateDescriptionResponseData()
                .description(description).language(language);
        return ResponseEntity.ok(new GenerateDescriptionResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<ImportProducts202Response> importProducts(MultipartFile file) {
        int created = productService.importCsv(file);
        ImportProducts202ResponseData data = new ImportProducts202ResponseData()
                .jobId("import-" + UUID.randomUUID())
                .message("Imported " + created + " product(s)");
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new ImportProducts202Response().success(true).data(data));
    }

    @Override
    public ResponseEntity<Resource> exportProducts(ProductStatus status) {
        return CsvSupport.download(productService.exportCsv(status), "products.csv");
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

    private ModelApiResponse ok(String message) {
        return new ModelApiResponse().success(true).message(message).timestamp(OffsetDateTime.now());
    }
}
