package app.g_agent.contact.dto;

public class ContactSaveResponse {
    private String contactId;

    public String getUserId() {
        return contactId;
    }

    public void setUserId(String contactId) {
        this.contactId = contactId;
    }
}