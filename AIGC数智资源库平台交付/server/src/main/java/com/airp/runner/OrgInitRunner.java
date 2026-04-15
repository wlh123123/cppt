package com.airp.runner;

import com.airp.service.org.OrgManageService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.function.BooleanSupplier;

/**
 * OrgInitRunner
 *
 * <p>应用启动完成后，初始化组织机构数据。</p>
 */
@Component
@RequiredArgsConstructor
public class OrgInitRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OrgInitRunner.class);

    private final OrgManageService orgManageService;

    @Override
    public void run(ApplicationArguments args) {
        initOrgData();
    }

    /**
     * 初始化组织机构数据（按依赖顺序执行）
     * 失败则重试3次（总尝试次数 = 1 + 3）
     */
    public void initOrgData() {
        log.info("开始初始化组织机构数据...");
        runWithRetry("教师", orgManageService::updateTeachersFromApi, 3);
        runWithRetry("学生", orgManageService::updateStudentsFromApi, 3);
        runWithRetry("学生组织架构树", orgManageService::updateStudentOrgStructureFromApi, 3);
        runWithRetry("教师组织架构树", orgManageService::updateTeacherOrgStructureFromApi, 3);
        log.info("组织机构数据初始化完成。");
    }

    /**
     * 带重试的任务执行器。
     *
     * <p>采用“首次尝试 + maxRetries 次重试”的策略执行任务；任一尝试返回 true
     * 则视为成功并立即结束；返回 false 或抛出异常均视为失败并继续重试，直至尝试次数耗尽。</p>
     *
     * @param name        任务名称（用于日志）
     * @param task        待执行任务，返回 true 表示成功、false 表示失败
     * @param maxRetries  最大重试次数（不含首次），例如 3 表示最多尝试 4 次
     */
    private void runWithRetry(String name, BooleanSupplier task, int maxRetries) {
        int attempt = 0;
        int totalAttempts = maxRetries + 1;
        while (attempt < totalAttempts) {
            attempt++;
            try {
                log.info("同步{}开始，尝试 {}/{}", name, attempt, totalAttempts);
                boolean ok = task.getAsBoolean();
                if (ok) {
                    log.info("同步{}成功（尝试 {}/{}）", name, attempt, totalAttempts);
                    return;
                } else {
                    log.warn("同步{}失败（尝试 {}/{}）", name, attempt, totalAttempts);
                }
            } catch (Exception e) {
                log.error("同步{}异常（尝试 {}/{}）：{}", name, attempt, totalAttempts, e.getMessage(), e);
            }
            // 小等待避免过快重试（1000ms）
            if (attempt < totalAttempts) {
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        log.error("同步{}最终失败（已尝试 {} 次）", name, totalAttempts);
    }
}


