package Backend.Entity;

public abstract class User implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private String phone = "";
    private String userId;
    private String name;
    private String email;
    private String username;
    private String password;
    public User(String userId, String firstName, String lastName, String email, String username, String password) {
        this.userId = userId;
        this.name = firstName + " " + lastName;
        this.email = email;
        this.username = username;
        setPassword(password);
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return name.split(" ",2)[0];
    }

    public void setFirstName(String firstName) {
        this.name = firstName + " " + getLastName();
    }

    public String getLastName() {
        return name.contains(" ") ? name.substring(name.indexOf(" ")+1) : "";
    }

    public void setLastName(String lastName) {
        this.name = getFirstName() + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        byte[] salt = new byte[16]; new java.security.SecureRandom().nextBytes(salt);
        this.password = java.util.Base64.getEncoder().encodeToString(salt) + ":" + java.util.Base64.getEncoder().encodeToString(derive(password,salt));
    }
    private static byte[] derive(String input,byte[] salt){
        javax.crypto.spec.PBEKeySpec spec=new javax.crypto.spec.PBEKeySpec(input.toCharArray(),salt,210000,256);
        try{return javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
        catch(java.security.GeneralSecurityException e){throw new IllegalStateException(e);}finally{spec.clearPassword();}
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public abstract Backend.Enumeration.UserRole getRole();
    public boolean checkPassword(String input) {
        if(input==null)return false;
        String[] parts=password.split(":",2); if(parts.length!=2)return false;
        return java.security.MessageDigest.isEqual(java.util.Base64.getDecoder().decode(parts[1]),derive(input,java.util.Base64.getDecoder().decode(parts[0])));
    }

    @Override
    public String toString() {
        return "UserId: " + getUserId()
                + "\nFirst Name: " + getFirstName()
                + "\nLast Name:" + getLastName()
                + "\nEmail: " + getEmail()
                + "\nUsername: " + getUsername();
    }
}
