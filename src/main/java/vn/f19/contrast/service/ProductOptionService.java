package vn.f19.contrast.service;

import vn.f19.contrast.dto.req.ProductOptionReqDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.dto.res.ResponseDto;

import java.util.List;

public interface ProductOptionService {
    ResponseDto createProductOption(ProductOptionReqDto productOptionReqDto);
    ResponseDto updateProductOption(Long id, ProductOptionReqDto productOptionReqDto);
    ResponseDto getProductOptionById(Long id);
    ResponseDto getProductOptionsByProductId(Long productId);
    ResponseDto getProductOptionsByProductIdAndType(Long productId, String optionType);
    ResponseDto deleteProductOption(Long id);
} 