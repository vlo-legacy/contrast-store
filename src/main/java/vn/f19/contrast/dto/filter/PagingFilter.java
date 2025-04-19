package vn.f19.contrast.dto.filter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.f19.contrast.constant.Constant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagingFilter {

    private int page;
    private int size;

    public PagingFilter(Integer page, Integer size) {
        if (page == null || page < 0) {
            page = Constant.PAGE.DEFAULT_PAGE_NUMBER;
        }
        if (size == null || size < 0) {
            size = Constant.PAGE.DEFAULT_SIZE;
        }
        this.size = size;
        this.page = page;
    }
}
