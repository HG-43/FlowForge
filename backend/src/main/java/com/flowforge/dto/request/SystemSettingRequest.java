package com.flowforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SystemSettingRequest {

    @NotBlank
    private String value;
}
