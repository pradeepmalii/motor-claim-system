package com.mcs.motor_claim_system.common.response;

import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

import static lombok.AccessLevel.PRIVATE;

@Getter
@Builder
@FieldDefaults(level = PRIVATE)
public class ApiErrorResponse {

    Instant timestamp;
    int status;
    String error;
    String message;
    String path;
}
