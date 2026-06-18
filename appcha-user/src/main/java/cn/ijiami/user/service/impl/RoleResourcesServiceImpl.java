package cn.ijiami.user.service.impl;

import cn.ijiami.framework.redis.service.RedisService;
import cn.ijiami.user.entity.RoleResources;
import cn.ijiami.user.mapper.RoleResourcesMapper;
import cn.ijiami.user.service.IRoleResourcesService;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 角色对应资源表 服务实现类
 * </p>
 *
 * @author dds
 * @since 2025-10-13
 */
@Slf4j
@Service
public class RoleResourcesServiceImpl extends ServiceImpl<RoleResourcesMapper, RoleResources> implements IRoleResourcesService {

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    private final static String ROLE_RESOURCES_KEY = "role_resources:";

    // 设置定时任务50s执行一次
    @Scheduled(cron = "0/30 * * * * ?")
    public void loadRoleResources() {
        QueryWrapper<RoleResources> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(RoleResources::getStatus, 1);
        List<RoleResources> roleResources = this.list(queryWrapper);
        // roleResources基于角色id分组, roleId为key, value为roleResources.getResourcePath
        Map<String, List<String>> roleResourcesMap = roleResources.stream().collect(Collectors.groupingBy(RoleResources::getRoleId, Collectors.mapping(RoleResources::getResourcePath, Collectors.toList())));
        roleResourcesMap.forEach((roleId, resourcePathList) -> {
            String key = ROLE_RESOURCES_KEY + roleId;
            log.info("角色:{},资源:{},key {}", roleId, JSON.toJSONString(resourcePathList), key);
            redisTemplate.opsForValue().set(key, JSON.toJSONString(resourcePathList));
        });
    }
}
