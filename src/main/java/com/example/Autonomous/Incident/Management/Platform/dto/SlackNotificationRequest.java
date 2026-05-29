package com.example.Autonomous.Incident.Management.Platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlackNotificationRequest {

    private String text;

    private List<SlackBlock> blocks;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SlackBlock {
        private String type;
        private SlackText text;
        private List<SlackField> fields;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SlackText {
        private String type;
        private String text;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SlackField {
        private String type;
        private String text;
    }
}
