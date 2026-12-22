package ma.gymapp.service;

/** Erreur prévue : un code HTTP et un message affiché à l'utilisateur. */
public class AppException extends RuntimeException {
    private final int status;

    public AppException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }
}
