package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request body for partially updating a tutoring offer (PATCH).
 * Only supplied (non-null) fields are changed; a field sent as null or
 * left out keeps its current value. A supplied blank value is invalid.
 */
public class TutoringOfferPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
    private String title;

    @Pattern(regexp = ".*\\S.*", message = "description must not be blank")
    private String description;

    @Size(min = 1, message = "topicTags must not be empty")
    private List<@NotBlank(message = "topic tags must not be blank") String> topicTags;

    private Long ownerId;

    public TutoringOfferPatchRequest() {
    }

    public TutoringOfferPatchRequest(String title, String description, List<String> topicTags, Long ownerId) {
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
