package com.ai.learn.client;

import java.util.Map;

/**
 * ClassName: Tasks
 * Package: com.ai.learn.client
 */
public class Tasks {
    // 任务类型
    private Task task;

    // 项目名称
    private String project;

    private String branch;

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public enum Task{
        REVIEW,
        QUERY,
        OTHER,
    }
}
