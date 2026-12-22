package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Tutor profile data returned by the API.
 */
public class TutorProfileResponse {

    private Long id;

    private String name;

    private String email;

    private String bio;

    private List<String> subjectTags;

    public TutorProfileResponse() {
    }

    public TutorProfileResponse(Long id, String name, String email, String bio, List<String> subjectTags) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.subjectTags = subjectTags;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(List<String> subjectTags) {
        this.subjectTags = subjectTags;
    }

}
