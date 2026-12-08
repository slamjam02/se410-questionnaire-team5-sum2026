package team5.question;

import java.util.ArrayList;
import java.util.List;

import team5.response.*;

public class CheckboxQuestion extends Question {

    private List<String> options = new ArrayList<String>();
    private transient java.util.concurrent.CompletableFuture<java.util.List<Integer>> responseHandler;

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
    public String display() {

        String stringDisplay = prompt + "\n";
        for(int optionIndex = 0; optionIndex < options.size(); optionIndex++) {
            stringDisplay += (optionIndex + 1) + ") " + options.get(optionIndex) + "\n";
        }

        return stringDisplay;

    }

    @Override
    public Response createResponse(){
        java.util.List<Integer> selections = this.responseHandler.join();
        return new CheckboxResponse(selections);
    }

    @Override
    public void take() {
        responseHandler = ui.getMultipleChoice(prompt, options);
    }

}
