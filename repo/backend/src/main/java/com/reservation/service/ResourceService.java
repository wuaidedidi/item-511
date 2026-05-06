package com.reservation.service;

import com.reservation.entity.Resource;
import com.reservation.exception.BusinessException;
import com.reservation.mapper.ResourceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资源服务类
 */
@Service
public class ResourceService {
    
    private static final Logger logger = LoggerFactory.getLogger(ResourceService.class);
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    /**
     * 根据ID查询资源
     */
    public Resource findById(Long id) {
        return resourceMapper.findById(id);
    }
    
    /**
     * 查询所有资源
     */
    public List<Resource> findAll() {
        return resourceMapper.findAll();
    }
    
    /**
     * 查询所有可用资源
     */
    public List<Resource> findAllAvailable() {
        return resourceMapper.findAllAvailable();
    }
    
    /**
     * 分页查询资源
     */
    public Map<String, Object> findByPage(String keyword, String type, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Resource> list = resourceMapper.findByPage(keyword, type, status, offset, size);
        int total = resourceMapper.count(keyword, type, status);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
    
    /**
     * 创建资源
     */
    public Resource create(Resource resource) {
        logger.info("创建资源: {}", resource.getName());
        
        if (resource.getStatus() == null) {
            resource.setStatus(1);
        }
        
        resourceMapper.insert(resource);
        return resource;
    }
    
    /**
     * 更新资源
     */
    public Resource update(Long id, Resource resource) {
        logger.info("更新资源: {}", id);
        
        Resource existing = resourceMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("资源不存在");
        }
        
        resource.setId(id);
        resourceMapper.update(resource);
        return resourceMapper.findById(id);
    }
    
    /**
     * 更新资源状态
     */
    public void updateStatus(Long id, Integer status) {
        logger.info("更新资源状态: id={}, status={}", id, status);
        
        Resource existing = resourceMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("资源不存在");
        }
        
        resourceMapper.updateStatus(id, status);
    }
    
    /**
     * 删除资源
     */
    public void delete(Long id) {
        logger.info("删除资源: {}", id);
        
        Resource existing = resourceMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("资源不存在");
        }
        
        resourceMapper.deleteById(id);
    }
    
    /**
     * 获取所有资源类型
     */
    public List<String> findAllTypes() {
        return resourceMapper.findAllTypes();
    }
    
    /**
     * 统计资源数量
     */
    public int countAll() {
        return resourceMapper.count(null, null, null);
    }
    
    /**
     * 统计可用资源数量
     */
    public int countAvailable() {
        return resourceMapper.count(null, null, 1);
    }
}
