package team5.question;

import team5.response.LinearScaleResponse;
import team5.response.Response;

public class LinearScaleQuestion extends Question{
    
    private int scaleLowerBound = 0;
    private int scaleUpperBound = 10;
    private transient java.util.concurrent.CompletableFuture<Integer> responseHandler;


    @Override
    public void edit() {

        String createPromptString = "Question prompt";
        String lowerBoundPromptString = "Scale minimum value";
        String upperBoundPromptString = "Scale maximum value";
        java.util.concurrent.CompletableFuture<String> promptHandler = ui.getString(createPromptString, super.prompt);
        java.util.concurrent.CompletableFuture<Integer> lowerHandler = ui.getInt(lowerBoundPromptString, this.scaleLowerBound);
        java.util.concurrent.CompletableFuture<Integer> upperHandler = ui.getInt(upperBoundPromptString, this.scaleUpperBound);

        ui.present();

        super.prompt = promptHandler.join();
        this.scaleLowerBound = lowerHandler.join();
        this.scaleUpperBound = upperHandler.join();
    }

    @Override
    public void take() {
        this.responseHandler = ui.getBoundedInt(this.prompt, this.scaleLowerBound, this.scaleUpperBound);
    }

    @Override
    public Response createResponse() {
        return new LinearScaleResponse(this.responseHandler.join());
    }
    public String display() {

        String stringDisplay = prompt + "\n";
        stringDisplay += "(Choice between " + scaleLowerBound + " and " + scaleUpperBound + ")\n";
        return stringDisplay;

    }

}
