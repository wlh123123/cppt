package com.airp.common.utils;

import cn.dev33.satoken.stp.StpUtil;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SecurityUtils
 * 
 * <p>维护当前请求线程内的用户标识与用户名，并在未显式设置时，通过 Sa-Token 做最小化回退。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
public class SecurityUtils {

    private static final Logger log = LoggerFactory.getLogger(SecurityUtils.class);

    /**
     * 登录ID前缀（与认证中心对齐）
     */
    private static final String LOGIN_ID_PREFIX = "jxzy:";

    /**
     * Session中存储的用户信息键
     */
    private static final String SESSION_USER_KEY = "orgUserInfo";

    private static final ThreadLocal<Long> CURRENT_USER_ID = new InheritableThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_USERNAME = new InheritableThreadLocal<>();
    private static final ThreadLocal<Object> CURRENT_USER = new InheritableThreadLocal<>();

    /**
     * 设置当前线程的用户ID。
     * @param userId 用户ID
     */
    public static void setCurrentUserId(Long userId) {
        CURRENT_USER_ID.set(userId);
        log.debug("设置当前线程userId: {}", userId);
    }

    /**
     * 设置当前线程的用户名。
     * @param username 用户名
     */
    public static void setCurrentUsername(String username) {
        CURRENT_USERNAME.set(username);
        log.debug("设置当前线程username: {}", username);
    }

    /**
     * 清理当前线程缓存的用户信息。
     */
    public static void clear() {
        CURRENT_USER_ID.remove();
        CURRENT_USERNAME.remove();
        CURRENT_USER.remove();
        log.debug("清理当前线程用户信息缓存");
    }

    /**
     * 从 Session 中获取用户信息对象。
     * @return 用户信息对象，不存在时返回 null
     */
    private static Object getOrgUserInfoFromSession() {
        try {
            if (StpUtil.isLogin()) {
                return StpUtil.getSession().get(SESSION_USER_KEY);
            }
        } catch (Throwable e) {
            log.warn("从Session获取用户信息失败", e);
        }
        return null;
    }

    /**
     * 从用户对象中反射获取指定属性值。
     * @param userObj 用户对象
     * @param methodName 方法名（如 "getId", "getUsername"）
     * @return 属性值，失败时返回 null
     */
    private static Object getFieldByReflection(Object userObj, String methodName) {
        if (userObj == null) {
            return null;
        }
        try {
            java.lang.reflect.Method method = userObj.getClass().getMethod(methodName);
            return method.invoke(userObj);
        } catch (Throwable e) {
            log.debug("反射调用方法 {} 失败", methodName, e);
            return null;
        }
    }

    /**
     * 从 loginId 中解析数字部分（去除前缀）。
     * @return 解析后的数字字符串，失败时返回 null
     */
    private static String parseNumericFromLoginId() {
        try {
            if (StpUtil.isLogin()) {
                String loginId = String.valueOf(StpUtil.getLoginId());
                String numeric = loginId.replace(LOGIN_ID_PREFIX, "");
                log.debug("从loginId解析数字部分 | 原始loginId: {} | 去除前缀'{}': {} | 是否纯数字: {}",
                    loginId, LOGIN_ID_PREFIX, numeric, numeric.matches("\\d+"));
                
                // 验证是否为纯数字
                if (!numeric.matches("\\d+")) {
                    log.warn("loginId解析结果不是纯数字: {}", numeric);
                    return null;
                }
                
                return numeric;
            } else {
                log.warn("用户未登录，无法解析loginId");
            }
        } catch (Throwable e) {
            log.warn("解析loginId失败", e);
        }
        return null;
    }

    /**
     * 获取当前用户ID，优先取线程缓存，其次尝试从 Sa-Token 中解析。
     *
     * <p>获取顺序：</p>
     * <ol>
     *   <li>ThreadLocal 中的缓存值</li>
     *   <li>Session 的 orgUserInfo.getId()</li>
     *   <li>从 loginId 解析（去除前缀后转换为数字）</li>
     *   <li>抛出未授权异常，强制用户重新登录</li>
     * </ol>
     *
     * @return 用户ID
     * @throws BusinessException 当无法获取用户ID时，抛出未授权异常
     */
    public static Long getUserId() {
        // 诊断日志：开始获取用户ID
        log.debug("开始获取用户ID...");
        
        // 1) 优先从 ThreadLocal 获取
        Long id = CURRENT_USER_ID.get();
        if (id != null) {
            log.debug("从ThreadLocal获取userId: {}", id);
            return id;
        }
        log.debug("ThreadLocal中无userId");

        // 2) 尝试从 Session 的 orgUserInfo 中解析
        Object userObj = getOrgUserInfoFromSession();
        if (userObj != null) {
            log.debug("Session中找到orgUserInfo对象");
            Object idObj = getFieldByReflection(userObj, "getId");
            if (idObj != null) {
                try {
                    Long userId = Long.valueOf(String.valueOf(idObj));
                    log.debug("从Session的orgUserInfo.getId()获取userId: {}", userId);
                    return userId;
                } catch (NumberFormatException e) {
                    log.warn("解析用户ID失败，idObj: {}", idObj, e);
                }
            } else {
                log.warn("Session的orgUserInfo.getId()为null");
            }
        } else {
            log.warn("Session中无orgUserInfo对象");
        }

        // 3) 退化到从 loginId 解析（去除前缀）
        log.debug("尝试从loginId解析userId...");
        String numeric = parseNumericFromLoginId();
        if (numeric != null && !numeric.isEmpty()) {
            log.debug("从loginId解析出数字: {}", numeric);
            try {
                Long userId = Long.valueOf(numeric);
                log.debug("成功将loginId转换为userId: {}", userId);
                return userId;
            } catch (NumberFormatException e) {
                log.warn("loginId解析的数字部分无法转换为Long，numeric: {}", numeric, e);
            }
        } else {
            log.warn("从loginId解析失败或结果为空");
        }

        // 4) 无法获取用户ID，抛出未授权异常，强制重新登录
        log.error("无法获取用户ID，用户身份信息丢失，需要重新登录");
        log.error("最终状态检查 | ThreadLocal: 无 | Session.orgUserInfo: 无 | loginId: 解析失败");
        throw new BusinessException(ResponseCode.UNAUTHORIZED, "用户身份信息已失效，请重新登录");
        //return 110L;
    }

    /**
     * 获取当前用户名。
     * 
     * <p>获取顺序：</p>
     * <ol>
     *   <li>ThreadLocal 中的缓存值</li>
     *   <li>Session 的 orgUserInfo.getUsername()</li>
     *   <li>Session 的 orgUserInfo.getName()</li>
     *   <li>抛出未授权异常，强制用户重新登录</li>
     * </ol>
     * 
     * <p><strong>注意</strong>：本方法不使用 loginId 作为用户名的兜底值，
     * 因为 loginId 解析出的数字（如 "123"）不是真实的用户名。
     * 如果无法从缓存或 Session 中获取到真实用户名，则直接抛出异常要求重新登录。</p>
     * 
     * @return 用户名（真实的用户名，不会返回用户ID）
     * @throws BusinessException 当无法获取真实用户名时，抛出未授权异常
     */
    public static String getUsername() {
        // 1) 优先从 ThreadLocal 获取
        String name = CURRENT_USERNAME.get();
        if (name != null && !name.isEmpty()) {
            log.debug("从ThreadLocal获取username: {}", name);
            return name;
        }

        // 2) 尝试从 Session 的 orgUserInfo 中解析 username 或 name
        Object userObj = getOrgUserInfoFromSession();
        if (userObj != null) {
            // 先尝试 username
            Object usernameObj = getFieldByReflection(userObj, "getUsername");
            if (usernameObj != null) {
                String username = String.valueOf(usernameObj);
                if (!username.isEmpty() && !"null".equalsIgnoreCase(username)) {
                    log.debug("从Session的orgUserInfo.getUsername()获取username: {}", username);
                    return username;
                }
            }
            
            // 再尝试 name
            Object nameObj = getFieldByReflection(userObj, "getName");
            if (nameObj != null) {
                String userName = String.valueOf(nameObj);
                if (!userName.isEmpty() && !"null".equalsIgnoreCase(userName)) {
                    log.debug("从Session的orgUserInfo.getName()获取username: {}", userName);
                    return userName;
                }
            }
        }

        // 3) 无法获取真实用户名，抛出未授权异常，强制重新登录
        log.error("无法获取真实用户名，用户身份信息丢失，需要重新登录");
        throw new BusinessException(ResponseCode.UNAUTHORIZED, "用户身份信息已失效，请重新登录");
        //return "liangwu";
    }

    /**
     * 缓存整个用户对象（如外部用户VO）。
     * @param user 任意用户对象
     */
    public static void setCurrentUser(Object user) {
        CURRENT_USER.set(user);
        log.debug("设置当前线程用户对象: {}", user != null ? user.getClass().getSimpleName() : "null");
    }

    /**
     * 获取缓存的用户对象（无回退逻辑）。
     * @param clazz 期望的类型
     * @param <T> 用户对象类型
     * @return 用户对象，类型不匹配或不存在时返回 null
     */
    @SuppressWarnings("unchecked")
    public static <T> T getCurrentUser(Class<T> clazz) {
        Object u = CURRENT_USER.get();
        if (clazz.isInstance(u)) {
            log.debug("获取缓存的用户对象，类型: {}", clazz.getSimpleName());
            return (T) u;
        }
        log.debug("未找到类型为 {} 的用户对象", clazz.getSimpleName());
        return null;
    }
}