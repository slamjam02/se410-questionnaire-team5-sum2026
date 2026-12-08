package team5.question;

import team5.response.EssayResponse;
import team5.response.Response;

public class EssayQuestion extends Question {


    private transient java.util.concurrent.CompletableFuture<String> responseHandler;

    @Override
    public void take() {
       this.responseHandler = ui.getString(this.prompt, "");
    }

    @Override
    public Response createResponse() {
        return new EssayResponse(this.responseHandler.join());
    }


}
