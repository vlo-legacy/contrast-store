package vn.f19.contrast.dto.filter;

import lombok.Data;

@Data
public class ProductOptionsFilter {
    private String keyWord;
    private String optionType;
    private Long productId;
}
