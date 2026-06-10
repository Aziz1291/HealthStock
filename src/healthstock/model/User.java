package healthstock.model;

public class User {
    private int id, idEtablissement;
    private String login, mdp, role;

    public User(int id, String login, String mdp, String role, int idEtablissement) {
        this.id = id; this.login = login; this.mdp = mdp;
        this.role = role; this.idEtablissement = idEtablissement;
    }

    public int getId()               { return id; }
    public String getLogin()         { return login; }
    public String getMdp()           { return mdp; }
    public String getRole()          { return role; }
    public int getIdEtablissement()  { return idEtablissement; }

    @Override public String toString() { return login + " [" + role + "]"; }
}
