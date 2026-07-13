package ecommerce.common.dto;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class PageDTO<D> {
    private List<D> data;
    private Integer total;
    private Boolean hasMore;
    private Integer page;
}
