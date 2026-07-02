package com.wz.agent.dto;

import lombok.Data;

@Data
public class CreateConversationRequest {

    private String title;
    private String modelProvider;
}
