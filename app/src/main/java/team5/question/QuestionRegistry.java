package team5.question;

import java.util.*;


public class QuestionRegistry {
    private static final List<String> questionTypeList = new ArrayList<>(Arrays.asList(
    "Matching Question", 
        "Date Question", 
        "Checkbox Quesiton", 
        "Radio Button Question", 
        "True/False Question", 
        "Essay Question", 
        "Short Response Question",
        "Linear Scale Question"
    ));

    public static List<String> getQuestionTypeList() {
        return new ArrayList<String>(questionTypeList);
    }

    public static Question getQuestionInstanceFromIndex(int chosenQuestion) {
        switch (chosenQuestion) {
            case 0:
                return new MatchingQuestion();
            case 1:
                return new DateQuestion();
            case 2:
                return new CheckboxQuestion();
            case 3:
                return new RadioButtonQuestion();
            case 4:
                return new TrueFalseQuestion();
            case 5:
                return new EssayQuestion();
            case 6:
                return new ShortResponseQuestion();
            case 7:
                return new LinearScaleQuestion();
            default:
                return null;
        }
    }
}
