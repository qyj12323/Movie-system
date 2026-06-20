package com.movie.dto;

import lombok.Data;

@Data
public class SecurityQuestionResponse {
    private Boolean enabled;
    private String question;
}

