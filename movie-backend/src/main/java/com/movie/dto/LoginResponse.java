package com.movie.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long id;
    private String phone;
    private String nickname;
    private String avatar;
    private Integer role;
    private String token;
}
