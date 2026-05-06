package com.reservation.service;

import com.reservation.dto.ReservationRequest;
import com.reservation.entity.Reservation;
import com.reservation.entity.Resource;
import com.reservation.exception.BusinessException;
import com.reservation.mapper.ReservationMapper;
import com.reservation.mapper.ResourceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预约服务类
 */
@Service
public class ReservationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReservationService.class);
    
    @Autowired
    private ReservationMapper reservationMapper;
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    /**
     * 根据ID查询预约
     */
    public Reservation findById(Long id) {
        return reservationMapper.findById(id);
    }
    
    /**
     * 分页查询预约
     */
    public Map<String, Object> findByPage(Long userId, Long resourceId, String status,
                                          LocalDate startDate, LocalDate endDate,
                                          int page, int size) {
        int offset = (page - 1) * size;
        List<Reservation> list = reservationMapper.findByPage(userId, resourceId, status, 
                                                               startDate, endDate, offset, size);
        int total = reservationMapper.count(userId, resourceId, status, startDate, endDate);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
    
    /**
     * 查询某日期所有预约（用于表格展示）
     */
    public List<Reservation> findByDate(LocalDate date) {
        return reservationMapper.findByDate(date);
    }
    
    /**
     * 查询某资源某日期的预约
     */
    public List<Reservation> findByResourceAndDate(Long resourceId, LocalDate date) {
        return reservationMapper.findByResourceAndDate(resourceId, date);
    }
    
    /**
     * 查询用户的预约
     */
    public List<Reservation> findByUserId(Long userId) {
        return reservationMapper.findByUserId(userId);
    }
    
    /**
     * 获取预约表格数据
     */
    public Map<String, Object> getScheduleData(LocalDate date) {
        List<Resource> resources = resourceMapper.findAllAvailable();
        List<Reservation> reservations = reservationMapper.findByDate(date);
        
        Map<String, Object> result = new HashMap<>();
        result.put("resources", resources);
        result.put("reservations", reservations);
        result.put("date", date);
        
        return result;
    }
    
    /**
     * 创建预约
     */
    public Reservation create(Long userId, ReservationRequest request) {
        logger.info("创建预约: userId={}, resourceId={}, date={}", 
                    userId, request.getResourceId(), request.getReserveDate());
        
        // 检查资源是否存在且可用
        Resource resource = resourceMapper.findById(request.getResourceId());
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        if (resource.getStatus() != 1) {
            throw new BusinessException("该资源当前不可用");
        }
        
        // 验证时间
        validateTime(request.getStartTime(), request.getEndTime());
        
        // 检查时间冲突
        if (hasConflict(request.getResourceId(), request.getReserveDate(), 
                       request.getStartTime(), request.getEndTime(), null)) {
            throw new BusinessException("该时段已被预约，请选择其他时间");
        }
        
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setResourceId(request.getResourceId());
        reservation.setReserveDate(request.getReserveDate());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setPurpose(request.getPurpose());
        reservation.setRemark(request.getRemark());
        reservation.setStatus("PENDING");
        
        reservationMapper.insert(reservation);
        logger.info("预约创建成功: id={}", reservation.getId());
        
        return reservationMapper.findById(reservation.getId());
    }
    
    /**
     * 更新预约
     */
    public Reservation update(Long id, ReservationRequest request) {
        logger.info("更新预约: {}", id);
        
        Reservation existing = reservationMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("预约不存在");
        }
        
        // 只有待审批的预约可以修改
        if (!"PENDING".equals(existing.getStatus())) {
            throw new BusinessException("只有待审批的预约可以修改");
        }
        
        // 验证时间
        validateTime(request.getStartTime(), request.getEndTime());
        
        // 检查时间冲突（排除当前预约）
        if (hasConflict(request.getResourceId(), request.getReserveDate(), 
                       request.getStartTime(), request.getEndTime(), id)) {
            throw new BusinessException("该时段已被预约，请选择其他时间");
        }
        
        existing.setResourceId(request.getResourceId());
        existing.setReserveDate(request.getReserveDate());
        existing.setStartTime(request.getStartTime());
        existing.setEndTime(request.getEndTime());
        existing.setPurpose(request.getPurpose());
        existing.setRemark(request.getRemark());
        
        reservationMapper.update(existing);
        return reservationMapper.findById(id);
    }
    
    /**
     * 更新预约状态（审批）
     */
    public void updateStatus(Long id, String status) {
        logger.info("更新预约状态: id={}, status={}", id, status);
        
        Reservation existing = reservationMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("预约不存在");
        }
        
        reservationMapper.updateStatus(id, status);
    }
    
    /**
     * 取消预约
     */
    public void cancel(Long id, Long userId) {
        logger.info("取消预约: id={}, userId={}", id, userId);
        
        Reservation existing = reservationMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("预约不存在");
        }
        
        // 只能取消自己的预约
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException("无权取消他人的预约");
        }
        
        reservationMapper.updateStatus(id, "CANCELLED");
    }
    
    /**
     * 删除预约
     */
    public void delete(Long id) {
        logger.info("删除预约: {}", id);
        
        Reservation existing = reservationMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("预约不存在");
        }
        
        reservationMapper.deleteById(id);
    }
    
    /**
     * 验证时间
     */
    private void validateTime(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new BusinessException("结束时间必须大于开始时间");
        }
        
        // 验证是否为半小时的倍数
        if (startTime.getMinute() % 30 != 0 || endTime.getMinute() % 30 != 0) {
            throw new BusinessException("时间必须为半小时的整数倍");
        }
    }
    
    /**
     * 检查时间冲突
     */
    public boolean hasConflict(Long resourceId, LocalDate date, 
                               LocalTime startTime, LocalTime endTime, Long excludeId) {
        return reservationMapper.countConflicts(resourceId, date, startTime, endTime, excludeId) > 0;
    }
    
    /**
     * 统计今日预约数
     */
    public int countToday() {
        return reservationMapper.countToday();
    }
    
    /**
     * 统计待审批预约数
     */
    public int countPending() {
        return reservationMapper.countPending();
    }
    
    /**
     * 按状态统计预约
     */
    public int countByStatus(String status) {
        return reservationMapper.countByStatus(status);
    }
    
    /**
     * 统计总预约数
     */
    public int countAll() {
        return reservationMapper.count(null, null, null, null, null);
    }
}
