package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Tutoring offer data returned by the API.
 */
public class TutoringOfferResponse {

    private Long id;

    private String title;

    private String description;

    private List<String> topicTags;

    private Long ownerId;

    public TutoringOfferResponse() {
    }

    public TutoringOfferResponse(Long id, String title, String description, List<String> topicTags, Long ownerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.topicTags = topicTags;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(List<String> topicTags) {
        this.topicTags = topicTags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

}
