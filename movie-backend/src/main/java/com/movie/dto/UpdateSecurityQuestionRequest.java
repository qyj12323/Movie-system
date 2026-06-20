package com.movie.dto;

import lombok.Data;

@Data
public class UpdateSecurityQuestionRequest {
    private String question;
    private String answer;
}

