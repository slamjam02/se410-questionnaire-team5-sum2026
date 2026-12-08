package team5;

import java.util.ArrayList;

import team5.io.ConsoleUI;
import team5.io.GraphicalUI;
import team5.io.SerializationController;
import team5.io.UserInterface;
import team5.questionnaire.Survey;
import team5.questionnaire.Test;

public class App {

    

    public static void displayMainMenu(UserInterface ui) {
        String mainMenuPrompt = "What would you like to do?";

        ArrayList<String> mainMenuOptions = new ArrayList<>();
        mainMenuOptions.add("Create new questionnaire");
        mainMenuOptions.add("Open existing questionnaire");
        mainMenuOptions.add("Quit");


        while(true) {

            java.util.concurrent.CompletableFuture<Integer> _mainMenuHandler = ui.getOneChoice(mainMenuPrompt, mainMenuOptions);
            ui.present();
            int selection = _mainMenuHandler.join();
            Survey loadedSurvey;

            switch (selection) {
                // Create new Questionnaire
                case 0:
                    try {
                        loadedSurvey = createQuestionnaire(ui);
                        loadedSurvey.create();
                        loadedSurvey.displaySurveyMenu();
                    } catch (NullPointerException e){

                    }
                    break;
                // Open exisitng Questionnaire
                case 1:
                    try{
                        loadedSurvey = openQuestionnaire(ui);
                        loadedSurvey.displaySurveyMenu();
                    } catch (Exception e) {

                    }
                    break;
                default:
                    System.exit(0);
            }

        }
    }



    private static Survey openQuestionnaire(UserInterface ui) {

        SerializationController serializer = new SerializationController();
        String fileName = serializer.getFilenameWithExtension(ui, ".sur");
        Survey survey = (Survey) serializer.readObjectFromFilename(fileName);
        survey.setUI(ui);
        if (survey != null) {
            ui.print("Successfully opened survey"); 
            ui.present();
        }
        return survey;

    }

    public static Survey createQuestionnaire(UserInterface ui) {
        String createQuestionnairePrompt = "Create Survey or Test";
        
        ArrayList<String> createQuestionnaireOptions = new ArrayList<>();
        createQuestionnaireOptions.add("Survey");
        createQuestionnaireOptions.add("Test");
        createQuestionnaireOptions.add("Cancel");

        ui.print("Surveys have no correct answers. Tests require you to enter correct answers for each question.");
        java.util.concurrent.CompletableFuture<Integer> _createHandler = ui.getOneChoice(createQuestionnairePrompt, createQuestionnaireOptions);
        ui.present();

        int selection = _createHandler.join();

        switch (selection) {
            case 0: 
                Survey newSurvey = new Survey();
                newSurvey.setUI(ui);
                return newSurvey;
            case 1:
                Test newTest = new Test();
                newTest.setUI(ui);
                return newTest;
            default:
                return null;
        }
    }

    

    public static void invalidArgumentsMessage(){
        System.out.println("\nError: invalid arguments provided.");
        System.out.println("For GUI, enter gui as first argument.");
        System.out.println("For CLI, enter cli as first argument.\n\n");
    }

    public static UserInterface createCanvasFromArgs(String[] args) {
        if (args.length == 0) {
            invalidArgumentsMessage();
            return null;
        }

        if (args[0].equalsIgnoreCase("cli")) {
            return new ConsoleUI();
        }
        else if (args[0].equalsIgnoreCase("gui")) {
            return new GraphicalUI();
        } 
        else  {
            invalidArgumentsMessage();
            return null;
        }
    }

    public static void main(String[] args) {

        UserInterface ui = createCanvasFromArgs(args);
        if (ui == null) {
            return;
        } 

        displayMainMenu(ui);
            

        
    }
}
