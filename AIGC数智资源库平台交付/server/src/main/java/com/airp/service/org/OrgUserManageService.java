package com.airp.service.org;

import com.airp.config.OrgApiConfig;
import com.airp.model.external.org.Result;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.List;

/**
 * OrgUserManageService
 *
 * <p>用户管理（对接外部组织用户服务）</p>
 *
 * <p>接口：GET /user/getInfo，返回用户详情（包含角色、岗位、部门及权限派生字段）。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/18
 */
@Service
public class OrgUserManageService {
    
    private static final Logger log = LoggerFactory.getLogger(OrgUserManageService.class);

    private static final String API_USER_INFO = "/user/getInfo";
    private static final String API_USER_UPDATE = "/user/update";

    @Resource
    private OrgApiConfig orgApiConfig;

    @Resource
    private RestTemplate restTemplate;

    /**
     * 获取用户详情（包含角色和权限, 它的接口是: user/getInfo）
     *
     * @param id 用户ID（可为空，按外部接口定义处理，支持字符串标识）
     * @param saToken 可选的 satoken 令牌；为空则使用配置中的默认值
     * @return Result<UserVo> 外部接口标准响应
     */
    public Result<UserVo> getUserInfo(String id, String saToken) {
        String baseUrl = orgApiConfig.getBaseUrl();
        String url = baseUrl + API_USER_INFO
                + (id != null ? ("?id=" + encode(id)) : "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String token = (saToken != null && !saToken.isEmpty()) ? saToken : orgApiConfig.getSaToken();
        if (token != null && !token.isEmpty()) {
            headers.add("satoken", token);
        }
        // 若有租户信息则一并传递
        String tenant = orgApiConfig.getXTenantKey();
        if (tenant != null && !tenant.isEmpty()) {
            headers.add("X-Tenant-Key", tenant);
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<ResultUserType> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                ResultUserType.class
        );
        
        // 打印原始返回报文
        log.info("getUserInfo 原始响应报文 - 状态码: {}, 响应体: {}", response.getStatusCode(), response.getBody());
        
        Result<UserVo> result = response.getBody();
        if (result != null) {
            log.info("getUserInfo 返回结果 - code: {}, message: {}, data: {}", 
                    result.getCode(), result.getMessage(), result.getData());
        }
        
        return result;
    }

    /**
     * 修改用户
     *
     * <p>接口：PUT /user/update</p>
     *
     * @param userDTO 用户修改数据（tenantCode 必填，其余按需）
     * @param saToken 可选的 satoken 令牌；为空则使用配置中的默认值
     * @return Result 外部接口标准响应
     */
    public Result updateUser(UserDTO userDTO, String saToken) {
        String baseUrl = orgApiConfig.getBaseUrl();
        String url = baseUrl + API_USER_UPDATE;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String token = (saToken != null && !saToken.isEmpty()) ? saToken : orgApiConfig.getSaToken();
        if (token != null && !token.isEmpty()) {
            headers.add("satoken", token);
        }
        // 传递租户：优先全局配置，其次使用 body 中的 tenantCode
        String tenant = orgApiConfig.getXTenantKey();
        if ((tenant == null || tenant.isEmpty()) && userDTO != null) {
            tenant = userDTO.getTenantCode();
        }
        if (tenant != null && !tenant.isEmpty()) {
            headers.add("X-Tenant-Key", tenant);
        }

        HttpEntity<UserDTO> entity = new HttpEntity<>(userDTO, headers);
        ResponseEntity<Result> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                entity,
                Result.class
        );
        return response.getBody();
    }

    public static class ResultUserType extends Result<UserVo> { }

    @Data
    public static class UserVo {
        private Long id;
        private String name;
        private String username;
        private String phone;
        private String email;
        private String headUrl;
        private String facultyNo;
        private String deptName;   // 部门名称（逗号分隔）
        private String postName;   // 岗位名称（逗号分隔）
        private String roleName;   // 角色名称（逗号分隔）
        private String type;       // 状态:0禁用 1启用

        private List<Dept> deptList;
        private List<Dept> postList;
        private List<Role> roleList;
    }

    @Data
    public static class Dept {
        private List<Dept> children;
        private Integer deleted;            // 0删除 1未删除
        private String deptType;
        private String gmtCreate;
        private String gmtUpdate;
        private Long id;
        private String latitude;
        private String name;               // 名称
        private Integer number;            // 排序号
        private Long parentId;          // 父ID
        private String secretKey;
        private Long sourceDeptId;
        private String tenantCode;         // 租户code
        private Integer type;              // 1部门 2专业群 3专业
        private String typeName;
        private Long userDeptId;
    }

    @Data
    public static class Role {
        private Integer deleted;
        private String description;        // 备注
        private String enname;             // 英文角色名称
        private String gmtCreate;
        private String gmtUpdate;
        private Integer id;
        private String name;               // 角色名称
        private Integer parentId;
        private String tenantCode;         // 租户code
        private Integer userRoleId;
    }

    @Data
    public static class UserDTO {
        private java.util.List<Long> deptIds;
        private String deptIdsString;
        private String deptName;    // 部门名称；分隔
        private String email;
        private String facultyNo;   // 教工号
        private String headUrl;     // 头像地址
        private Long id;
        private String name;        // 姓名(加密)
        private String password;    // 密码（加密）
        private String phone;       // 手机号
        private java.util.List<Long> roleIds;
        private String tenantCode;  // 租户code（必填）
        private String username;    // 用户名
    }

    private static String encode(String s) {
        if (s == null) {
            return "";
        }
        try {
            return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return s;
        }
    }
}
