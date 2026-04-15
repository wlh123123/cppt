package com.airp.scheduler;

import com.airp.service.biz.course.AirpCourseServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时刷新课程状态任务：每4小时执行一次
 */
// @Component
public class CourseStatusScheduler {

    private static final Logger log = LoggerFactory.getLogger(CourseStatusScheduler.class);

    private final AirpCourseServiceImpl courseService;

    public CourseStatusScheduler(AirpCourseServiceImpl courseService) {
        this.courseService = courseService;
    }

    /**
     * 每4小时刷新一次课程状态
     */
    @Scheduled(cron = "0 0 0/4 * * ?")
    public void refreshCourseStatuses() {
        try {
            int total = courseService.refreshCourseStatuses();
            log.info("定时刷新课程状态完成，更新总数={}", total);
        } catch (Exception e) {
            log.error("定时刷新课程状态失败: {}", e.getMessage(), e);
        }
    }
}




