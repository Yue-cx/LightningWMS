package com.lightningwms.modules.outbound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.outbound.entity.OutPickTask;
import com.lightningwms.modules.outbound.vo.PickTaskDetailVO;
import com.lightningwms.modules.outbound.vo.PickTaskListVO;

public interface PickTaskService extends IService<OutPickTask> {

    PageResponse<PickTaskListVO> pageTasks(long current, long size, String taskNo, String waveNo, String assigneeName, String status);

    java.util.List<PickTaskListVO> listTasksForExport(String taskNo, String waveNo, String assigneeName, String status);

    PickTaskDetailVO getTaskDetail(Long id);

    void receiveTask(Long id);

    void startTask(Long id);

    void finishTask(Long id);
}
