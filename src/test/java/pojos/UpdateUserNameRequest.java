package pojos;

public class UpdateUserNameRequest {
    private String name;

    public UpdateUserNameRequest() {}

    public UpdateUserNameRequest(String name) {
        this.name = name;
    }

    // Getter & setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
