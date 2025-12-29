package com.tpv.backend.utils;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessage {
    private String subject;
    private String body;
}
