package ecommerce.common.controller;

import ecommerce.common.dto.ApiResponse;
import ecommerce.common.dto.PageDTO;
import ecommerce.common.service.BaseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

public abstract class BaseController<D, ID> {

    protected abstract BaseService<D, ID> getService();

    @GetMapping
    public ApiResponse<PageDTO<D>> getAll(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int limit, HttpServletRequest request) {
        return ApiResponse.success(getService().findAll(page, limit), "success.get_all");
    }

    @GetMapping("/{id}")
    public ApiResponse<D> getById(@PathVariable ID id) {
        D data = getService().findById(id);
        return ApiResponse.success(data, "success.get_detail");
    }

    @PostMapping
    public ApiResponse<D> create(@RequestBody D dtoD) {
        D createdData = getService().save(dtoD);
        return ApiResponse.success(createdData, "success.create");
    }

    @PutMapping("/{id}")
    public ApiResponse<D> update(@PathVariable ID id, @RequestBody D dtoD) {
        D updatedData = getService().update(id, dtoD);
        return ApiResponse.success(updatedData, "success.update");
    }

    @DeleteMapping("/remove")
    public ApiResponse<Void> delete(@PathVariable ID id) {
        getService().delete(id);
        return ApiResponse.success(null, "success.delete");
    }
}
