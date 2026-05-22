package com.example.workorder.dto;

import javax.validation.constraints.Size;

public class TaskActionRequest {

    @Size(max = 1024, message = "审批意见不能超过1024字符")
    private String commentText;

    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }
}
