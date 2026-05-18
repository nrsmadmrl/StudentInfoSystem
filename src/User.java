public class User {

    private String username;
    private String password;
    private String role;
    private String fullName;
    private String referenceId;

    public User(String username, String password, String role,String fullName, String referenceId) {
        this.username    = username;
        this.password    = password;
        this.role        = role;
        this.fullName    = fullName;
        this.referenceId = referenceId;
    }

    public String toFileString() {
        return username + "|" + password + "|" + role + "|" + fullName + "|" + referenceId;
    }

    public static User fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) return null;
        return new User(parts[0], parts[1], parts[2], parts[3], parts[4]);
    }

    public String getUsername()              { return username; }
    public void   setUsername(String v)      { this.username = v; }
    public String getPassword()              { return password; }
    public void   setPassword(String v)      { this.password = v; }
    public String getRole()                  { return role; }
    public void   setRole(String v)          { this.role = v; }
    public String getFullName()              { return fullName; }
    public void   setFullName(String v)      { this.fullName = v; }
    public String getReferenceId()           { return referenceId; }
    public void   setReferenceId(String v)   { this.referenceId = v; }

    @Override
    public String toString() { return fullName + " (" + role + ")"; }
}