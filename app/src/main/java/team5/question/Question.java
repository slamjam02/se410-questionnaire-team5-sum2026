package team5.question;
import java.io.Serializable;

import team5.io.UserInterface;
import team5.response.Response;

public abstract class Question implements Serializable{

    protected String prompt = "";
    protected transient UserInterface ui;


    public void edit() {
        String createPromptString = "Question prompt";

        java.util.concurrent.CompletableFuture<String> handler = ui.getString(createPromptString, this.prompt);
        ui.present();
        this.prompt = handler.join();
    }
    public abstract void take();
    public String display() {

        String stringDisplay = prompt + "\n";

        return stringDisplay;

    }
    public abstract Response createResponse();
    public String getPrompt() {
        return prompt;
    }
    public void setUI(UserInterface ui) {
        this.ui = ui;
    }

}
