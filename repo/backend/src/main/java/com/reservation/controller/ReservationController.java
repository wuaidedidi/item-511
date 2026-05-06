package com.reservation.controller;

import com.reservation.dto.ApiResponse;
import com.reservation.dto.ReservationRequest;
import com.reservation.entity.Reservation;
import com.reservation.entity.User;
import com.reservation.service.ReservationService;
import com.reservation.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 预约控制器
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    
    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);
    
    @Autowired
    private ReservationService reservationService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取当前登录用户
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.findByUsername(authentication.getName());
    }
    
    /**
     * 分页查询预约列表（管理员可查看所有，普通用户只能查看自己的）
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) Long resourceId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        User currentUser = getCurrentUser();
        Long userId = "ADMIN".equals(currentUser.getRole()) ? null : currentUser.getId();
        
        Map<String, Object> result = reservationService.findByPage(userId, resourceId, status, 
                                                                    startDate, endDate, page, size);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取预约表格数据（用于日历/表格视图）
     */
    @GetMapping("/schedule")
    public ApiResponse<Map<String, Object>> getSchedule(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        Map<String, Object> result = reservationService.getScheduleData(date);
        return ApiResponse.success(result);
    }
    
    /**
     * 获取我的预约
     */
    @GetMapping("/my")
    public ApiResponse<List<Reservation>> getMyReservations() {
        User currentUser = getCurrentUser();
        List<Reservation> reservations = reservationService.findByUserId(currentUser.getId());
        return ApiResponse.success(reservations);
    }
    
    /**
     * 获取预约详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Reservation> getById(@PathVariable Long id) {
        Reservation reservation = reservationService.findById(id);
        return ApiResponse.success(reservation);
    }
    
    /**
     * 创建预约
     */
    @PostMapping
    public ApiResponse<Reservation> create(@Valid @RequestBody ReservationRequest request) {
        User currentUser = getCurrentUser();
        Reservation reservation = reservationService.create(currentUser.getId(), request);
        return ApiResponse.success("预约创建成功，等待审批", reservation);
    }
    
    /**
     * 更新预约
     */
    @PutMapping("/{id}")
    public ApiResponse<Reservation> update(@PathVariable Long id, 
                                           @Valid @RequestBody ReservationRequest request) {
        Reservation updated = reservationService.update(id, request);
        return ApiResponse.success("预约更新成功", updated);
    }
    
    /**
     * 审批预约
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        reservationService.updateStatus(id, body.get("status"));
        return ApiResponse.success("预约状态更新成功", null);
    }
    
    /**
     * 取消预约
     */
    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        reservationService.cancel(id, currentUser.getId());
        return ApiResponse.success("预约已取消", null);
    }
    
    /**
     * 删除预约
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        reservationService.delete(id);
        return ApiResponse.success("预约删除成功", null);
    }
}
