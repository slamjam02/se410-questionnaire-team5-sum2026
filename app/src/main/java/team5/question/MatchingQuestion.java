package team5.question;

import java.util.ArrayList;
import java.util.List;
import team5.response.*;

public class MatchingQuestion extends Question {


    private List<String> firstColumnOptions = new ArrayList<String>();
    private List<String> secondColumnOptions = new ArrayList<String>();
    private transient java.util.concurrent.CompletableFuture<java.util.List<team5.Pair<Character, Character>>> responseHandler;


    @Override
    public void edit() {

        String createPromptString = "Question prompt";
        String firstColumnString = "First column options";
        String secondColumnString = "Second column options";
        java.util.concurrent.CompletableFuture<String> promptHandler = ui.getString(createPromptString, super.prompt);
        java.util.concurrent.CompletableFuture<java.util.List<String>> firstHandler = ui.getStringList(firstColumnString, this.firstColumnOptions);
        java.util.concurrent.CompletableFuture<java.util.List<String>> secondHandler = ui.getStringList(secondColumnString, this.secondColumnOptions);

        ui.present();

        super.prompt = promptHandler.join();
        this.firstColumnOptions = firstHandler.join();
        this.secondColumnOptions = secondHandler.join();
    }

    @Override
    public void take() {
        this.responseHandler = ui.getMatch(this.prompt, this.firstColumnOptions, this.secondColumnOptions);
    }

    @Override
    public Response createResponse() {
        return new MatchingResponse(this.responseHandler.join());
    }

    @Override
    public String display() {
        String stringDisplay = prompt + "\n";
        for(int optionIndex = 0; optionIndex < firstColumnOptions.size(); optionIndex++) {
            stringDisplay += firstColumnOptions.get(optionIndex) + "\t\t" + secondColumnOptions.get(optionIndex) + "\n";
        }

        return stringDisplay;
    }

}
