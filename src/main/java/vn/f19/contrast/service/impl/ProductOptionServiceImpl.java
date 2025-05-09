package vn.f19.contrast.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.f19.contrast.dto.req.ProductOptionReqDto;
import vn.f19.contrast.dto.res.GridResDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.Product;
import vn.f19.contrast.entity.ProductOption;
import vn.f19.contrast.exception.ResourceNotFoundException;
import vn.f19.contrast.mapper.ProductOptionMapper;
import vn.f19.contrast.repository.ProductOptionRepository;
import vn.f19.contrast.repository.ProductRepository;
import vn.f19.contrast.service.ProductOptionService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductOptionServiceImpl implements ProductOptionService {

    private final ProductOptionRepository productOptionRepository;
    private final ProductRepository productRepository;
    private final ProductOptionMapper productOptionMapper;

    @Override
    @Transactional
    public ResponseDto createProductOption(ProductOptionReqDto productOptionReqDto) {
        // Verify product exists
        Product product = productRepository.findById(productOptionReqDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + productOptionReqDto.getProductId()));
        
        // Use mapper to create entity
        ProductOption productOption = productOptionMapper.toEntity(productOptionReqDto, product);
        
        ProductOption savedProductOption = productOptionRepository.save(productOption);
        return new ResponseDto(productOptionMapper.toDto(savedProductOption));
    }

    @Override
    @Transactional
    public ResponseDto updateProductOption(Long id, ProductOptionReqDto productOptionReqDto) {
        ProductOption productOption = productOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tùy chọn sản phẩm với mã: " + id));
        
        // Verify product exists
        Product product = productRepository.findById(productOptionReqDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + productOptionReqDto.getProductId()));
        
        // Use mapper to update entity
        productOptionMapper.updateEntityFromDto(productOptionReqDto, productOption, product);
        
        ProductOption updatedProductOption = productOptionRepository.save(productOption);
        return new ResponseDto(productOptionMapper.toDto(updatedProductOption));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductOptionById(Long id) {
        ProductOption productOption = productOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tùy chọn sản phẩm với mã: " + id));
        return new ResponseDto(productOptionMapper.toDto(productOption));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductOptionsByProductId(Long productId) {
        // Verify product exists
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + productId);
        }
        
        List<ProductOption> productOptions = productOptionRepository.findByProductId(productId);
        List<ProductOptionResDto> optionDtos = productOptionMapper.toDtoList(productOptions);
        
        return new ResponseDto(new GridResDto(optionDtos.size(), optionDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductOptionsByProductIdAndType(Long productId, String optionType) {
        // Verify product exists
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + productId);
        }
        
        List<ProductOption> productOptions = productOptionRepository.findByProductIdAndOptionType(productId, optionType);
        List<ProductOptionResDto> optionDtos = productOptionMapper.toDtoList(productOptions);
        
        return new ResponseDto(new GridResDto(optionDtos.size(), optionDtos));
    }

    @Override
    @Transactional
    public ResponseDto deleteProductOption(Long id) {
        if (!productOptionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy tùy chọn sản phẩm với mã: " + id);
        }
        productOptionRepository.deleteById(id);
        return new ResponseDto("Tùy chọn sản phẩm đã được xóa thành công");
    }
} 