package ecommerce.common.service;

import ecommerce.common.dto.PageDTO;
import ecommerce.common.exception.ResourceNotFoundException;
import ecommerce.common.mapper.BaseMapper;
import ecommerce.common.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public abstract class BaseServiceImpl<T, D, ID> implements BaseService<D, ID> {

    protected abstract BaseRepository<T, ID> getRepository();

    protected abstract BaseMapper<T, D> getMapper();

    protected abstract String getNotFoundMessageCode();

    @Override
    public List<D> findAll() {
        List<T> entities = getRepository().findAll();
        return getMapper().toDtoList(entities);
    }

    @Override
    public D findById(ID id) {
        T entity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getNotFoundMessageCode(), id));
        return getMapper().toDto(entity);
    }

    @Override
    @Transactional
    public D save(D dto) {
        T entity = getMapper().toEntity(dto);
        T savedEntity = getRepository().save(entity);
        return getMapper().toDto(savedEntity);
    }

    @Override
    @Transactional
    public D update(ID id, D dto) {
        getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getNotFoundMessageCode(), id));

        T entityToUpdate = getMapper().toEntity(dto);
        T updatedEntity = getRepository().save(entityToUpdate);
        return getMapper().toDto(updatedEntity);
    }

    @Override
    @Transactional
    public void delete(ID id) {
        T entity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getNotFoundMessageCode(), id));
        getRepository().delete(entity);
    }

    @Override
    @Transactional
    public D create(D dto) {
        T entity = getMapper().toEntity(dto);
        T saveEntity = getRepository().save(entity);
        return getMapper().toDto(saveEntity);
    }

    @Override
    public PageDTO<D> findAll(int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<T> result = getRepository().findAll(pageable);
        return new PageDTO<>(
                getMapper().toDtoList(result.getContent()),
                (int) result.getTotalElements(),
                result.hasNext(),
                page);
    }
}