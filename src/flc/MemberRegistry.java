package flc;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds pre-registered members of Furzefield Leisure Centre.
 * Supports optional addition of new members at runtime.
 */
public class MemberRegistry {

    private final List<Member> members = new ArrayList<>();
    private int idGen = 101;

    public MemberRegistry() {
        // 10 pre-registered members
        addMember("Alice Patel");
        addMember("Ben Okafor");
        addMember("Chloe Nkrumah");
        addMember("Daniel Walsh");
        addMember("Emma Thornton");
        addMember("Felix Moreira");
        addMember("Grace Liu");
        addMember("Harry Sinclair");
        addMember("Isla Johansson");
        addMember("James Blackwood");
    }

    private void addMember(String name) {
        String email = name.toLowerCase().replace(" ", ".") + "@flc.co.uk";
        members.add(new Member(idGen++, name, email));
    }

    /** Register a brand-new member and return them. */
    public Member register(String name) {
        String email = name.toLowerCase().replace(" ", ".") + "@flc.co.uk";
        Member m = new Member(idGen++, name, email);
        members.add(m);
        return m;
    }

    public Member findById(int id) {
        return members.stream()
                .filter(m -> m.getMemberId() == id)
                .findFirst().orElse(null);
    }

    public List<Member> getAllMembers() { return members; }

    public void printAll() {
        System.out.println("\n  Pre-registered Members:");
        System.out.println("  " + "-".repeat(45));
        for (Member m : members) {
            System.out.println("  " + m);
        }
    }
}
