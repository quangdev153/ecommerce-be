package ecommerce.common.service;

import ecommerce.common.dto.PageDTO;

import java.util.List;

public interface BaseService<D,ID> {
    D create(D dto);

    D update(ID id, D dto);

    void delete(ID id);

    D findById(ID id);

    List<D> findAll();

    PageDTO<D> findAll(int page, int limit);

    D save(D dto);

}
