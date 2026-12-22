package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Request body for replacing a tutor profile (PUT).
 * The client sends the full editable state, so all fields are required.
 */
public class TutorProfileReplaceRequest {

    @NotBlank(message = "name must not be blank")
    private String name;

    @NotBlank(message = "email must not be blank")
    @Email(message = "email must be a valid email address")
    private String email;

    @NotBlank(message = "bio must not be blank")
    private String bio;

    @NotEmpty(message = "subjectTags must not be empty")
    private List<@NotBlank(message = "subject tags must not be blank") String> subjectTags;

    public TutorProfileReplaceRequest() {
    }

    public TutorProfileReplaceRequest(String name, String email, String bio, List<String> subjectTags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.subjectTags = subjectTags;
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

    public List<@NotBlank(message = "subject tags must not be blank") String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(List<@NotBlank(message = "subject tags must not be blank") String> subjectTags) {
        this.subjectTags = subjectTags;
    }

}
