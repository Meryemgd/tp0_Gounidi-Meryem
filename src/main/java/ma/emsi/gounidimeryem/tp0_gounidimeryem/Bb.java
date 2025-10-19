package ma.emsi.gounidimeryem.tp0_gounidimeryem;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Backing bean pour la page JSF index.xhtml.
 */
@Named("bb")
@ViewScoped
public class Bb implements Serializable {

    private static final long serialVersionUID = 1L;

    private String roleSysteme;
    private boolean roleSystemeChangeable = true;
    private List<SelectItem> listeRolesSysteme;
    private String question;
    private String reponse;
    private final StringBuilder conversation = new StringBuilder();

    @Inject
    private FacesContext facesContext;

    public String getRoleSysteme() {
        if (roleSysteme == null) {
            ensureRolesInitialised();
            if (!listeRolesSysteme.isEmpty()) {
                roleSysteme = Objects.toString(listeRolesSysteme.get(0).getValue(), "");
            }
        }
        return roleSysteme;
    }

    public void setRoleSysteme(String roleSysteme) {
        this.roleSysteme = roleSysteme;
    }

    public boolean isRoleSystemeChangeable() {
        return roleSystemeChangeable;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public String getConversation() {
        return conversation.toString();
    }

    public void setConversation(String conversation) {
        this.conversation.setLength(0);
        if (conversation != null) {
            this.conversation.append(conversation);
        }
    }

    /**
     * Envoyez la question au serveur.
     * @return null pour rester sur la même page.
     */
    public String envoyer() {
        if (question == null || question.isBlank()) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Texte question vide", "Il manque le texte de la question");
            facesContext.addMessage(null, message);
            return null;
        }

        StringBuilder responseBuilder = new StringBuilder("||");
        if (conversation.length() == 0) {
            responseBuilder.append(getRoleSysteme().toUpperCase(Locale.FRENCH)).append("\n");
            roleSystemeChangeable = false;
        }
        responseBuilder.append(question.toLowerCase(Locale.FRENCH)).append("||");

        this.reponse = responseBuilder.toString();
        appendConversation();
        return null;
    }

    public String nouveauChat() {
        return "index";
    }

    public List<SelectItem> getRolesSysteme() {
        ensureRolesInitialised();
        return listeRolesSysteme;
    }

    private void appendConversation() {
        conversation.append("== Utilisateur:\n")
                .append(question)
                .append("\n== Serveur:\n")
                .append(reponse)
                .append("\n");
    }

    private void ensureRolesInitialised() {
        if (listeRolesSysteme != null) {
            return;
        }

        listeRolesSysteme = new ArrayList<>();

        String role = """
                Vous êtes un assistant précieux. Vous aidez l'utilisateur à trouver l'information dont il a besoin.
                Si l'utilisateur tape une question, vous y répondez.
                """;
        listeRolesSysteme.add(new SelectItem(role, "Assistant"));

        role = """
                Vous êtes interprète. Vous traduisez de l'anglais vers le français et du français vers l'anglais.
                Si l'utilisateur tape un texte français, vous le traduisez en anglais.
                Si l'utilisateur tape un texte en anglais, vous le traduisez en français.
                Si le texte ne contient qu'un à trois mots, donnez quelques exemples d'utilisation de ces mots en anglais.
                """;
        listeRolesSysteme.add(new SelectItem(role, "Traducteur Anglais-Français"));

        role = """
                Vous êtes un guide de voyage. Si l'utilisateur saisit le nom d'un pays ou d'une ville,
                vous leur dites quels sont les principaux endroits à visiter dans le pays ou la ville.
                Vous pouvez également indiquer le prix moyen d'un repas.
                """;
        listeRolesSysteme.add(new SelectItem(role, "Guide touristique"));
    }
}

