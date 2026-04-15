package com.airp.service.org.cache;

import com.airp.model.external.org.service.OrgUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 组织用户缓存：存储教师/学生的 userId -> name 映射，便于响应层快速取值
 */
@Component
public class OrgUserCache {

    private static OrgUserCache INSTANCE;

    private final Map<String, OrgUserEntry> cache = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> typeIndex = new HashMap<>();

    @PostConstruct
    public void init() {
        INSTANCE = this;
    }

    public static OrgUserCache getInstance() {
        return INSTANCE;
    }

    public synchronized void refreshUsers(String userType, List<OrgUser> users) {
        if (StringUtils.isBlank(userType) || users == null || users.isEmpty()) {
            return;
        }
        Set<String> newIds = new HashSet<>();
        for (OrgUser user : users) {
            if (user == null || StringUtils.isBlank(user.getId())) {
                continue;
            }
            OrgUserEntry entry = new OrgUserEntry(
                    user.getId(),
                    StringUtils.defaultIfBlank(user.getName(), user.getUsername()),
                    user.getUsername(),
                    userType
            );
            cache.put(user.getId(), entry);
            newIds.add(user.getId());
        }
        Set<String> previousIds = typeIndex.get(userType);
        if (previousIds != null) {
            for (String oldId : previousIds) {
                if (!newIds.contains(oldId)) {
                    cache.remove(oldId);
                }
            }
        }
        typeIndex.put(userType, newIds);
    }

    public String getDisplayName(String userId) {
        if (StringUtils.isBlank(userId)) {
            return null;
        }
        OrgUserEntry entry = cache.get(userId);
        if (entry == null) {
            return null;
        }
        return entry.getDisplayName();
    }

    private static final class OrgUserEntry {
        private final String userId;
        private final String name;
        private final String username;
        private final String type;

        private OrgUserEntry(String userId, String name, String username, String type) {
            this.userId = userId;
            this.name = name;
            this.username = username;
            this.type = type;
        }

        private String getDisplayName() {
            return StringUtils.isNotBlank(name) ? name : username;
        }
    }
}



