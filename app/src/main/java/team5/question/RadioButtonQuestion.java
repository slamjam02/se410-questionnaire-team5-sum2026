package team5.question;

import java.util.ArrayList;
import java.util.List;

import team5.response.RadioButtonResponse;
import team5.response.Response;

public class RadioButtonQuestion extends Question {

    private List<String> options = new ArrayList<String>();
    private transient java.util.concurrent.CompletableFuture<Integer> responseHandler;

    @Override
    public void edit() {

        String createPromptString = "Question prompt";
        String optionString = "Options";
        java.util.concurrent.CompletableFuture<String> promptHandler = ui.getString(createPromptString, super.prompt);
        java.util.concurrent.CompletableFuture<java.util.List<String>> optionsHandler = ui.getStringList(optionString, this.options);

        ui.present();

        super.prompt = promptHandler.join();
        this.options = optionsHandler.join();
    }


    @Override
    public void take() {

        this.responseHandler = ui.getOneChoice(this.prompt, this.options);

    }

    @Override
    public Response createResponse(){
        return new RadioButtonResponse(this.responseHandler.join());
    }

    @Override
    public String display() {

        String stringDisplay = prompt + "\n";
        for(int optionIndex = 0; optionIndex < options.size(); optionIndex++) {
            stringDisplay += (optionIndex + 1) + ") " + options.get(optionIndex) + "\n";
        }

        return stringDisplay;

    }
}
