package team5.question;

import team5.response.Response;
import team5.response.TrueFalseResponse;

public class TrueFalseQuestion extends Question {
    private transient java.util.concurrent.CompletableFuture<Boolean> responseHandler;

    @Override
    public void take() {
       this.responseHandler = ui.getTrueFalse(this.prompt);
    }

    @Override
    public Response createResponse() {
        return new TrueFalseResponse(this.responseHandler.join());
    }


}
