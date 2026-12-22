package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

import ma.gymapp.model.User;
import ma.gymapp.model.UserProfile;
import ma.gymapp.service.UserService;
import ma.gymapp.web.Session;

/** Profil de l'utilisateur et IMC. */
public class ProfilePage {
    public static String show(User user, Session session) {
        UserProfile profile = user.getProfile();
        boolean isEmpty = profile.getAge() == 0;

        String goals = "";
        for (String goal : UserService.GOALS) {
            String checked = goal.equals(profile.getFitnessGoal()) ? " checked" : "";
            goals += "<label class=\"choice\"><input type=\"radio\" name=\"fitnessGoal\" value=\"" + goal + "\"" + checked
                    + "><span><b>" + goal + "</b></span></label>";
        }
        String levels = "";
        for (String level : UserService.LEVELS) levels += option(level, level, level.equals(profile.getActivityLevel()));

        String content = """
            <div class="grid-profile">
              <article class="panel">
                <div class="panel-head"><h3>Mes informations</h3></div>
                <form method="post" action="/profile" class="form-grid">
                  <label><span>Âge</span><input name="age" type="number" min="12" max="100" value="%s" required></label>
                  <label><span>Taille (cm)</span><input name="height" type="number" min="100" max="250" step="0.1" value="%s" required></label>
                  <label><span>Poids (kg)</span><input name="weight" type="number" min="25" max="300" step="0.1" value="%s" required></label>
                  <label><span>Mon niveau</span><select name="activityLevel">%s</select></label>
                  <fieldset class="wide choice-group"><legend>Mon objectif</legend>%s</fieldset>
                  <div class="form-actions"><button class="btn btn-primary">Enregistrer mon profil</button></div>
                </form>
              </article>
              <article class="panel">
                <div class="panel-head"><h3>Mon IMC</h3></div>%s
                <p class="muted small note">L’IMC est un indicateur général, il ne remplace pas un avis médical.</p>
              </article>
            </div>""".formatted(
                isEmpty ? "" : profile.getAge(), isEmpty ? "" : profile.getHeight(), isEmpty ? "" : profile.getWeight(),
                levels, goals, BmiView.show(profile.getHeight(), profile.getWeight()));
        return page(user, session, "/profile", "Mon profil", content);
    }
}
