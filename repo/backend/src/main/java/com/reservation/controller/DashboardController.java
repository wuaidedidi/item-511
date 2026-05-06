package com.reservation.controller;

import com.reservation.dto.ApiResponse;
import com.reservation.service.ReservationService;
import com.reservation.service.ResourceService;
import com.reservation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 仪表盘控制器
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ResourceService resourceService;
    
    @Autowired
    private ReservationService reservationService;
    
    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUsers", userService.countAll());
        stats.put("totalResources", resourceService.countAll());
        stats.put("availableResources", resourceService.countAvailable());
        stats.put("totalReservations", reservationService.countAll());
        stats.put("todayReservations", reservationService.countToday());
        stats.put("pendingReservations", reservationService.countPending());
        stats.put("approvedReservations", reservationService.countByStatus("APPROVED"));
        
        return ApiResponse.success(stats);
    }
}
