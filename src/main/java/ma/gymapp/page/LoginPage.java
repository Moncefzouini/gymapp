package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

/** Connexion et inscription. */
public class LoginPage {
    public static String show(boolean registering, String error) {
        String message = error.isEmpty() ? "" : "<div class=\"notice error\">" + esc(error) + "</div>";
        return document(message + """
            <main class="auth">
              <section class="auth-hero">
                <div class="logo"><span class="logo-mark">%s</span>Gym<b>App</b></div>
                <div class="hero-copy">
                  <p class="eyebrow">Coach fitness personnel</p>
                  <h1>Entraînez-vous.<br>Mangez mieux.<br><em>Progressez.</em></h1>
                  <p class="hero-intro">Des programmes d’entraînement et des menus générés selon votre profil, et un suivi clair de votre évolution.</p>
                </div>
                <ul class="hero-features">
                  <li><span>%s</span>Plans d’entraînement sur 1 à 12 semaines</li>
                  <li><span>%s</span>Menus équilibrés de 21 repas</li>
                  <li><span>%s</span>Courbe de poids et historique</li>
                </ul>
              </section>
              <section class="auth-panel">
                <div class="auth-card">
                  <div class="auth-tabs">
                    <a href="/"%s>Connexion</a>
                    <a href="/register"%s>Inscription</a>
                  </div>
                  %s
                </div>
              </section>
            </main>""".formatted(icon("dumbbell"), icon("dumbbell"), icon("meal"), icon("chart"),
                registering ? "" : " class=\"active\"", registering ? " class=\"active\"" : "",
                registering ? registerForm() : loginForm()));
    }

    private static String loginForm() {
        return """
            <h2>Bon retour 👋</h2>
            <p class="muted">Connectez-vous pour retrouver votre espace.</p>
            <form method="post" action="/login" class="stack">
              <label><span>Email ou identifiant</span><input name="email" required placeholder="vous@exemple.com"></label>
              <label><span>Mot de passe</span><input type="password" name="password" required></label>
              <button class="btn btn-primary btn-block">Se connecter</button>
            </form>""";
    }

    private static String registerForm() {
        return """
            <h2>Créer un compte</h2>
            <p class="muted">Quelques secondes suffisent pour commencer.</p>
            <form method="post" action="/register" class="stack">
              <label><span>Nom complet</span><input name="name" maxlength="100" required></label>
              <label><span>Email</span><input type="email" name="email" maxlength="150" required></label>
              <label><span>Mot de passe (8 caractères minimum)</span><input type="password" name="password" minlength="8" required></label>
              <button class="btn btn-primary btn-block">Créer mon compte</button>
            </form>""";
    }
}
