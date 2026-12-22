package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

import java.util.List;
import java.util.Map;
import ma.gymapp.model.User;
import ma.gymapp.web.Session;

/** Gestion des comptes par l'administrateur : /users?search=salma ou /users?edit=3. */
public class UsersPage {
    public static String show(User admin, Session session, List<User> users, Map<String, String> params) {
        String search = params.getOrDefault("search", "");
        User edited = null;
        String rows = "";
        for (User user : users) {
            if (String.valueOf(user.getId()).equals(params.get("edit"))) edited = user;
            String text = (user.getName() + " " + user.getEmail()).toLowerCase();
            if (text.contains(search.toLowerCase())) rows += row(user, admin);
        }

        String content = """
            <div class="grid-admin">
              <article class="panel">%s</article>
              <article class="panel">
                <div class="panel-head"><h3>%d compte(s)</h3>
                  <form method="get" action="/users"><input type="search" name="search" class="search" placeholder="Rechercher puis Entrée" value="%s"></form>
                </div>
                <div class="table-wrap"><table>
                  <thead><tr><th>Nom</th><th>Email</th><th>Rôle</th><th></th></tr></thead><tbody>%s</tbody>
                </table></div>
              </article>
            </div>""".formatted(form(edited), users.size(), esc(search), rows);
        return page(admin, session, "/users", "Utilisateurs", content);
    }

    private static String row(User user, User admin) {
        // L'administrateur ne peut pas supprimer son propre compte.
        String delete = user == admin ? "" : deleteButton("/users/delete", hidden("id", user.getId()), "Supprimer");
        return """
            <tr><td><b>%s</b></td><td>%s</td><td><span class="badge">%s</span></td>
            <td><div class="row-actions"><a class="btn btn-small" href="/users?edit=%d">Modifier</a>%s</div></td></tr>""".formatted(
                esc(user.getName()), esc(user.getEmail()), user.getRole(), user.getId(), delete);
    }

    /** Le même formulaire sert pour créer (edited = null) et pour modifier. */
    private static String form(User edited) {
        boolean isNew = edited == null;
        return """
            <div class="panel-head"><h3>%s</h3></div>
            <form method="post" action="/users/save" class="stack">
              %s
              <label><span>Nom complet</span><input name="name" maxlength="100" value="%s" required></label>
              <label><span>Email</span><input name="email" type="email" maxlength="150" value="%s" required></label>
              <label><span>Mot de passe</span><input name="password" type="password" minlength="8"%s>
                <small class="muted">%s</small></label>
              <div class="form-actions"><button class="btn btn-primary">Enregistrer</button>%s</div>
            </form>""".formatted(
                isNew ? "Créer un utilisateur" : "Modifier l’utilisateur",
                hidden("id", isNew ? "" : edited.getId()),
                isNew ? "" : esc(edited.getName()),
                isNew ? "" : esc(edited.getEmail()),
                isNew ? " required" : "",
                isNew ? "8 caractères minimum." : "Laissez vide pour garder le mot de passe actuel.",
                isNew ? "" : "<a href=\"/users\" class=\"btn btn-ghost\">Annuler</a>");
    }
}
