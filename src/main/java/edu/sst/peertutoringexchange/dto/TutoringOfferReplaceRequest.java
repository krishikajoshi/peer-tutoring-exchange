package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Request body for replacing a tutoring offer (PUT).
 * The client sends the full editable state, so all fields are required.
 */
public class TutoringOfferReplaceRequest {

    @NotBlank(message = "title must not be blank")
    private String title;

    @NotBlank(message = "description must not be blank")
    private String description;

    @NotEmpty(message = "topicTags must not be empty")
    private List<@NotBlank(message = "topic tags must not be blank") String> topicTags;

    @NotNull(message = "ownerId is required")
    private Long ownerId;

    public TutoringOfferReplaceRequest() {
    }

    public TutoringOfferReplaceRequest(String title, String description, List<String> topicTags, Long ownerId) {
        this.title = title;
        this.description = description;
        this.topicTags = topicTags;
        this.ownerId = ownerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<@NotBlank(message = "topic tags must not be blank") String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(List<@NotBlank(message = "topic tags must not be blank") String> topicTags) {
        this.topicTags = topicTags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

}
