package team5.io;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public abstract class UserInterface  {

    public abstract void present();
    public abstract CompletableFuture<String> getString(String prompt, String autoFillString);
    public abstract CompletableFuture<Integer> getInt(String prompt);
    public abstract CompletableFuture<Integer> getInt(String characterLimitPromptString, int autoFillInt);
    public abstract CompletableFuture<java.util.Date> getDate(String prompt);
    public abstract CompletableFuture<java.util.List<String>> getStringList(String prompt);
    public abstract CompletableFuture<java.util.List<String>> getStringList(String prompt, List<String> autoFillList);
    public abstract CompletableFuture<java.util.List<team5.Pair<Character,Character>>> getMatch(String prompt, List<String> firstCol, List<String> secondCol);
    public abstract CompletableFuture<Integer> getOneChoice(String prompt, List<String> options);
    public abstract CompletableFuture<java.util.List<Integer>> getMultipleChoice(String prompt, List<String> options);
    public abstract CompletableFuture<Boolean> getTrueFalse(String prompt);
    public abstract CompletableFuture<Integer> getBoundedInt(String prompt, int scaleLowerBound, int scaleUpperBound);
    public abstract void print(String text);


}
