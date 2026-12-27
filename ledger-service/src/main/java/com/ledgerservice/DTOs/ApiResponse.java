package com.ledgerservice.DTOs;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ApiResponse <T>{

    private boolean success;

    private String message;

    private T data;
}
