package team5.question;

import team5.response.ShortResponse;
import team5.response.Response;

public class ShortResponseQuestion extends Question {

    private int characterLimit = 100;
    private transient java.util.concurrent.CompletableFuture<String> responseHandler;

    public void edit() {
        String createPromptString = "Question prompt";
        String characterLimitPromptString = "Character limit";
        java.util.concurrent.CompletableFuture<String> promptHandler = ui.getString(createPromptString, this.prompt);
        java.util.concurrent.CompletableFuture<Integer> limitHandler = ui.getInt(characterLimitPromptString, this.characterLimit);

        ui.present();

        this.prompt = promptHandler.join();
        this.characterLimit = limitHandler.join();
    }

    @Override
    public void take() {
       this.responseHandler = ui.getString(this.prompt, "");
    }

    @Override
    public Response createResponse() {
        return new ShortResponse(this.responseHandler.join());
    }


}
