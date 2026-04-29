package flc;

/**
 * Represents a pre-registered member of Furzefield Leisure Centre.
 */
public class Member {
    private final int memberId;
    private final String name;
    private final String email;

    public Member(int memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
    }

    public int getMemberId() { return memberId; }
    public String getName()   { return name; }
    public String getEmail()  { return email; }

    @Override
    public String toString() {
        return "[" + memberId + "] " + name + " (" + email + ")";
    }
}
