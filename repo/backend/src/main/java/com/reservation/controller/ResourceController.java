package com.reservation.controller;

import com.reservation.dto.ApiResponse;
import com.reservation.entity.Resource;
import com.reservation.service.ResourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 资源控制器
 */
@RestController
@RequestMapping("/api/resources")
public class ResourceController {
    
    private static final Logger logger = LoggerFactory.getLogger(ResourceController.class);
    
    @Autowired
    private ResourceService resourceService;
    
    /**
     * 分页查询资源列表
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Map<String, Object> result = resourceService.findByPage(keyword, type, status, page, size);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取所有可用资源
     */
    @GetMapping("/available")
    public ApiResponse<List<Resource>> getAvailable() {
        List<Resource> resources = resourceService.findAllAvailable();
        return ApiResponse.success(resources);
    }
    
    /**
     * 获取所有资源类型
     */
    @GetMapping("/types")
    public ApiResponse<List<String>> getTypes() {
        List<String> types = resourceService.findAllTypes();
        return ApiResponse.success(types);
    }
    
    /**
     * 获取资源详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Resource> getById(@PathVariable Long id) {
        Resource resource = resourceService.findById(id);
        return ApiResponse.success(resource);
    }
    
    /**
     * 创建资源
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Resource> create(@RequestBody Resource resource) {
        Resource created = resourceService.create(resource);
        return ApiResponse.success("资源创建成功", created);
    }
    
    /**
     * 更新资源
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Resource> update(@PathVariable Long id, @RequestBody Resource resource) {
        Resource updated = resourceService.update(id, resource);
        return ApiResponse.success("资源更新成功", updated);
    }
    
    /**
     * 更新资源状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        resourceService.updateStatus(id, body.get("status"));
        return ApiResponse.success("状态更新成功", null);
    }
    
    /**
     * 删除资源
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        resourceService.delete(id);
        return ApiResponse.success("资源删除成功", null);
    }
}
