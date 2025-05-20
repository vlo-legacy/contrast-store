package vn.f19.contrast.service;

import org.springframework.data.domain.Pageable;
import vn.f19.contrast.dto.filter.ProductOptionsFilter;
import vn.f19.contrast.dto.req.ProductOptionReqDto;
import vn.f19.contrast.dto.res.ResponseDto;

public interface ProductOptionService {
    ResponseDto createProductOption(ProductOptionReqDto productOptionReqDto);
    ResponseDto getProductOptions(ProductOptionsFilter productOptionsFilter, Pageable pageable);
    ResponseDto updateProductOption(Long id, ProductOptionReqDto productOptionReqDto);
    ResponseDto getProductOptionById(Long id);
    ResponseDto getProductOptionsByProductId(Long productId);
    ResponseDto getProductOptionsByProductIdAndType(Long productId, String optionType);
    ResponseDto deleteProductOption(Long id);
} 