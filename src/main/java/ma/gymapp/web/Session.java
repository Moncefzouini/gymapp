package ma.gymapp.web;

/** Ce que le serveur retient d'un utilisateur connecté. */
public class Session {
    public final int userId;

    /** Message à afficher une seule fois, sur la prochaine page. */
    public String message = "";
    public String error = "";

    /** Vrai pendant un appel à l'IA : évite deux générations en même temps. */
    public boolean generating = false;

    /** Vrai si l'utilisateur a choisi le mode clair. */
    public boolean light = false;

    public Session(int userId) {
        this.userId = userId;
    }
}
