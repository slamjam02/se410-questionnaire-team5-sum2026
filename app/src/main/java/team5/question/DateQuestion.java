package team5.question;

import team5.response.DateResponse;
import team5.response.Response;

public class DateQuestion extends Question{


    private transient java.util.concurrent.CompletableFuture<java.util.Date> responseHandler;


    @Override
    public void take() {
        this.responseHandler = ui.getDate(this.prompt);
    }

    @Override
    public Response createResponse() {
        return new DateResponse(this.responseHandler.join());
    }



}
