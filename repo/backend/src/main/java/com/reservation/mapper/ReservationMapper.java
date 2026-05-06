package com.reservation.mapper;

import com.reservation.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 预约Mapper接口
 */
@Mapper
public interface ReservationMapper {
    
    /**
     * 根据ID查询预约
     */
    Reservation findById(@Param("id") Long id);
    
    /**
     * 查询所有预约
     */
    List<Reservation> findAll();
    
    /**
     * 分页查询预约
     */
    List<Reservation> findByPage(@Param("userId") Long userId,
                                 @Param("resourceId") Long resourceId,
                                 @Param("status") String status,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate,
                                 @Param("offset") int offset, 
                                 @Param("limit") int limit);
    
    /**
     * 统计预约数量
     */
    int count(@Param("userId") Long userId,
              @Param("resourceId") Long resourceId,
              @Param("status") String status,
              @Param("startDate") LocalDate startDate,
              @Param("endDate") LocalDate endDate);
    
    /**
     * 查询某日期所有预约（用于表格展示）
     */
    List<Reservation> findByDate(@Param("reserveDate") LocalDate reserveDate);
    
    /**
     * 查询某资源某日期的预约
     */
    List<Reservation> findByResourceAndDate(@Param("resourceId") Long resourceId,
                                            @Param("reserveDate") LocalDate reserveDate);
    
    /**
     * 查询用户的预约
     */
    List<Reservation> findByUserId(@Param("userId") Long userId);
    
    /**
     * 检查时间冲突
     */
    int countConflicts(@Param("resourceId") Long resourceId,
                       @Param("reserveDate") LocalDate reserveDate,
                       @Param("startTime") LocalTime startTime,
                       @Param("endTime") LocalTime endTime,
                       @Param("excludeId") Long excludeId);
    
    /**
     * 插入预约
     */
    int insert(Reservation reservation);
    
    /**
     * 更新预约
     */
    int update(Reservation reservation);
    
    /**
     * 更新预约状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 删除预约
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 统计今日预约数
     */
    int countToday();
    
    /**
     * 统计待审批预约数
     */
    int countPending();
    
    /**
     * 按状态统计预约
     */
    int countByStatus(@Param("status") String status);
}
