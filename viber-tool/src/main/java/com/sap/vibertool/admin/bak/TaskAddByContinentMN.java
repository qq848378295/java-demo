package com.sap.vibertool.admin.bak;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;
import com.sap.vibertool.admin.constant.ResourceConstant;
import com.sap.vibertool.admin.constant.TaskStatus;
import com.sap.vibertool.admin.model.TaskModel;
import com.sap.vibertool.admin.rule.CountryBlackList;
import com.sap.vibertool.admin.util.AdminUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Slf4j
public class TaskAddByContinentMN {

    static void main() {

        AdminUtil.checkAuthorization();
        List<TaskModel> taskList = AdminUtil.registerTaskList();
        // // 创建任务
        String proxySession = AdminUtil.maxProxySession(taskList);

        Set<String> taskSet = new HashSet<>();
        taskList.forEach(e -> {
            if (TaskStatus.RUNNING.name().equals(e.getStatus()) || TaskStatus.PAUSED.name().equals(e.getStatus())) {
                taskSet.add(e.getCountry() + ":" + e.getResourceId());
            }
        });
        String x = "MN";
        List<String> strings = new ArrayList<>();
        for (String s : x.split("\n")) {
            if (!strings.contains(s)) {
                strings.add(s);
            }
        }

        int addTask = 0;
        for (String country : strings) {
            if (StrUtil.isBlank(country)) {
                continue;
            }
            List<String> resourceIdListOrigin = new ArrayList<>();
            resourceIdListOrigin.add(ResourceConstant.MVJUVC);

            List<String> resourceIdList = new ArrayList<>();

            resourceIdListOrigin.forEach(id -> {
                String k = country + ":" + id;
                if (!taskSet.contains(k)) {
                    resourceIdList.add(id);
                }
            });
            if (resourceIdList.isEmpty()) {
                log.info(country + " 任务已存在");
                continue;
            }
            JSONObject json = AdminUtil.addTask(country, proxySession, resourceIdList);
            addTask += resourceIdList.size();
            log.info(country + "创建任务:" + json);
        }
        log.info("最终创建任务:{}", addTask);
        System.exit(0);
    }
}
