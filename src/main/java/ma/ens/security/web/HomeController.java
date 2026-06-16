package ma.ens.security.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {
    
    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    @GetMapping("/")
    public String home(Model model, @AuthenticationPrincipal OAuth2User user) {
        logger.info("Accès à la page d'accueil - Utilisateur authentifié: {}", (user != null));
        
        if (user != null) {
            model.addAttribute("isAuthenticated", true);
            model.addAttribute("userName", user.getAttribute("name"));
            String email = user.getAttribute("email");
            logger.info("Utilisateur connecté: {}", email != null ? email : "email non disponible");
        } else {
            model.addAttribute("isAuthenticated", false);
        }
        return "index";
    }

    @GetMapping("/profile")
    public String profile(Model model, @AuthenticationPrincipal OAuth2User user) {
        logger.info("Accès à la page de profil - Utilisateur: {}", user != null ? "connecté" : "non connecté");
        
        if (user == null) {
            logger.warn("Tentative d'accès au profil sans authentification");
            return "redirect:/";
        }
        
        String name = user.getAttribute("name");
        String email = user.getAttribute("email");
        String picture = user.getAttribute("picture");
        
        logger.info("Affichage du profil pour: {} ({})", name != null ? name : "Nom inconnu", email != null ? email : "Email inconnu");
        
        model.addAttribute("name", name);
        model.addAttribute("email", email);
        model.addAttribute("picture", picture);
        model.addAttribute("givenName", user.getAttribute("given_name"));
        model.addAttribute("familyName", user.getAttribute("family_name"));
        model.addAttribute("locale", user.getAttribute("locale"));
        
        return "profile";
    }
    
    @GetMapping("/login")
    public String login() {
        logger.info("Accès à la page de login");
        return "login";
    }
    
    // Méthode de diagnostic - Ajoutez ceci
    @GetMapping("/check-auth")
    @ResponseBody
    public String checkAuth(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            return "Non authentifié";
        }
        return "Authentifié ! Email: " + user.getAttribute("email") + ", Nom: " + user.getAttribute("name");
    }
    
    // Test de vue - Ajoutez ceci
    @GetMapping("/test-view")
    public String testView(Model model) {
        model.addAttribute("name", "Test User");
        model.addAttribute("email", "test@example.com");
        model.addAttribute("picture", "");
        return "profile";
    }
}