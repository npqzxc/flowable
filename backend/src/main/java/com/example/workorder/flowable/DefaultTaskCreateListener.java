package com.example.workorder.flowable;

import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DefaultTaskCreateListener implements TaskListener {

    private static final long serialVersionUID = 1L;
    private static final Logger log = LoggerFactory.getLogger(DefaultTaskCreateListener.class);

    @Override
    public void notify(DelegateTask delegateTask) {
        log.info("创建审批节点: taskId={}, taskName={}, assignee={}, processInstanceId={}",
            delegateTask.getId(),
            delegateTask.getName(),
            delegateTask.getAssignee(),
            delegateTask.getProcessInstanceId());
    }
}
