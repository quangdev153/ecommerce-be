package ecommerce.common.mapper;


import java.util.List;

public interface BaseMapper<T, D> {
    D toDto(T entity);

    T toEntity(D dto);

    List<D> toDtoList(List<T> entityList);
}
