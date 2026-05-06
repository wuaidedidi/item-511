package com.reservation.mapper;

import com.reservation.entity.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 资源Mapper接口
 */
@Mapper
public interface ResourceMapper {
    
    /**
     * 根据ID查询资源
     */
    Resource findById(@Param("id") Long id);
    
    /**
     * 查询所有资源
     */
    List<Resource> findAll();
    
    /**
     * 查询所有可用资源
     */
    List<Resource> findAllAvailable();
    
    /**
     * 分页查询资源
     */
    List<Resource> findByPage(@Param("keyword") String keyword, 
                              @Param("type") String type,
                              @Param("status") Integer status,
                              @Param("offset") int offset, 
                              @Param("limit") int limit);
    
    /**
     * 统计资源数量
     */
    int count(@Param("keyword") String keyword, 
              @Param("type") String type,
              @Param("status") Integer status);
    
    /**
     * 插入资源
     */
    int insert(Resource resource);
    
    /**
     * 更新资源
     */
    int update(Resource resource);
    
    /**
     * 更新资源状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 删除资源
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 获取所有资源类型
     */
    List<String> findAllTypes();
}
