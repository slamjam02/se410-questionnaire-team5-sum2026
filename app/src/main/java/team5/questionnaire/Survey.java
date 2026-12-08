package team5.questionnaire;
import team5.io.CSVExporter;
import team5.io.SerializationController;
import team5.io.TxtExporter;
import team5.io.UserInterface;
import team5.question.Question;
import team5.question.QuestionRegistry;
import team5.response.Response;

import java.io.FileNotFoundException;
import java.io.Serializable;
import java.util.*;

public class Survey implements Serializable {
    private static final long serialVersionUID = 10L;

    protected transient UserInterface ui;

    protected ArrayList<Question> questions = new ArrayList<>();
    protected String title;

    public void setUI(UserInterface ui) {
        this.ui = ui;
        for(Question question : questions){
            question.setUI(ui);
        }
    }
    
    public String getFilename(String prompt, String autofill) {
        String filename;
        
        java.util.concurrent.CompletableFuture<String> _handler = ui.getString(prompt, autofill);
        ui.present();
        filename = _handler.join();
        return filename;
    }

    public void save() {
        SerializationController serializer = new SerializationController();

        try {
            String outname = serializer.writeObjectWithFilename(this, title, ".sur");
            ui.print("Survey successfully saved to \"" + outname + "\"");
            ui.present();
        } catch (Exception e) {
            ui.print("Exception occurred. Please try again.");
            ui.print("Details: " + e.getLocalizedMessage());
            ui.present();
        }
    }

    public void displaySurveyMenu() {
        String mainMenuPrompt = "What would you like to do?";

        ArrayList<String> mainMenuOptions = new ArrayList<>();
        mainMenuOptions.add("Display survey");
        mainMenuOptions.add("Take survey");
        mainMenuOptions.add("Save survey");
        mainMenuOptions.add("Export survey to TXT");
        mainMenuOptions.add("Export responses to CSV");
        mainMenuOptions.add("Tabulate responses");
        mainMenuOptions.add("Edit survey");
        mainMenuOptions.add("Back to main menu");

        while(true) {

            java.util.concurrent.CompletableFuture<Integer> _handler = ui.getOneChoice(mainMenuPrompt, mainMenuOptions);
            ui.present();
            int selection = _handler.join();

            switch (selection) {
                // Display
                case 0:
                    ui.print(display());
                    ui.present();
                    break;
                case 1:
                    take();
                    break;
                case 2:
                    save();
                    break;
                case 3:
                    exportSurvey();
                    break;
                case 4:
                    exportResponses();
                    break;
                case 5:
                    tabulate();
                    break;
                case 6:
                    edit();
                    break;
                default:
                    return;
            }

        }
    }

    protected void exportSurvey() {
        try {
            TxtExporter exporter = new TxtExporter(title);
            exporter.print(display());
            exporter.closeFile();
            
            ui.print("Survey successfully exported to \"" + title + ".txt\"");
            ui.present();
        } catch (Exception e) {
            ui.print("Exception occurred. Please try again.");
            ui.print("Details: " + e.getLocalizedMessage());
            ui.present();
        }
    }

	protected List<ResponseSet> gatherResponseSets() throws Exception {
		ArrayList<Object> responseSetObjects = (new SerializationController()).getAllObjectsFromFilesWithPrefixAndSuffix(title, ".res");
		ArrayList<ResponseSet> responseSets = new ArrayList<>();

		if (responseSetObjects == null || responseSetObjects.size() == 0) {
			throw new FileNotFoundException("No response files found in working directory.");
		}

		for (Object obj : responseSetObjects) {
			if (obj instanceof ResponseSet) {
				responseSets.add((ResponseSet) obj);
			} else {
				throw new IncompatibleClassChangeError("One of the ResponseSets could not be cast correctly.");
			}
		}

		return responseSets;
	}

    protected void exportResponses() {
        try {
			List<ResponseSet> responseSets = gatherResponseSets();
            CSVExporter exporter = new CSVExporter();
            exporter.createFile(title);

            for(int questionIndex = 0; questionIndex < questions.size(); questionIndex++) {
                exporter.append(questions.get(questionIndex).getPrompt());
                for(ResponseSet responseSet: responseSets) {
                    exporter.append(responseSet.getResponses().get(questionIndex).toString());
                }
                exporter.newLine();
            }
            String filename = exporter.closeFile();

            ui.print("Successfully exported to \"" + filename + "\".");
            ui.present();

        } catch (Exception e) {
            ui.print("Error: " + e.getMessage());
            ui.present();
            return;
        }
        
    }

    protected void tabulate() {
        try {
			List<ResponseSet> responseSets = gatherResponseSets();
			for (int i = 0; i < questions.size(); i++) {
				ArrayList<Response> responses = new ArrayList<>();
				for (ResponseSet rs : responseSets) {
					responses.add(rs.getResponses().get(i));
				}
				ui.print("Question " + (i + 1) + "\n" + this.questions.get(i).display());
				ui.print(responses.get(0).tabulate(responses));
			}
			ui.present();
        } catch (Exception e) {
            ui.print("Error: " + e.getMessage());
            ui.present();
        }
    }

    public void create(){

        int currentQuestionNumber = 1;
        String questionTypePrompt = "Choose question type";
        List<String> questionTypeList = QuestionRegistry.getQuestionTypeList();
        questionTypeList.add("Done");

        while(true) {

            ui.print("Question " + currentQuestionNumber);
            java.util.concurrent.CompletableFuture<Integer> _choiceHandler = ui.getOneChoice(questionTypePrompt, questionTypeList);
            ui.present();

            int listChoiceIndex = _choiceHandler.join();

            if (listChoiceIndex == questionTypeList.size() - 1) { break; }
            
            Question currentQuestion = QuestionRegistry.getQuestionInstanceFromIndex(listChoiceIndex);
            currentQuestion.setUI(ui);
            currentQuestion.edit();
			addQuestion(currentQuestion);

            currentQuestionNumber++;

        }

        String surveyTitlePrompt = "Enter a title for your survey";
        java.util.concurrent.CompletableFuture<String> _titleHandler = ui.getString(surveyTitlePrompt, "");
        ui.present();
        this.title = _titleHandler.join();
        
        
        ui.print("Your survey has been created.");
        ui.present();
        
    }

	protected void addQuestion(Question question) {
		this.questions.add(question);
	}

    public void edit(){
    
        String surveyTitlePrompt = "Survey title";
        java.util.concurrent.CompletableFuture<String> _titleHandler2 = ui.getString(surveyTitlePrompt, title);
        ui.present();
        title = _titleHandler2.join();
        

        ArrayList<String> questionList = new ArrayList<>();
        for(int questionIndex = 0; questionIndex < questions.size(); questionIndex++){
            questionList.add("Question " + (questionIndex + 1));
        }
        questionList.add("Done");

        while(true){
            String questionEditPrompt = "Edit question";

            java.util.concurrent.CompletableFuture<Integer> _editHandler = ui.getOneChoice(questionEditPrompt, questionList);
            ui.present();
            int selection = _editHandler.join();
            

            try {
				editQuestion(selection);
            } catch (IndexOutOfBoundsException e) {
                return;
            }
        }

    }

	protected void editQuestion(int index) {
		questions.get(index).edit();
	}

    public void take(){
        
        ArrayList<Response> responses = new ArrayList<>();

        ui.print("Taking survey: " + title);

        for(int questionIndex = 0; questionIndex < questions.size(); questionIndex++){
            ui.print("Question " + (questionIndex + 1));
            Question currentQuestion = questions.get(questionIndex);
            currentQuestion.take();
        }

        ui.present();

        for(int questionIndex = 0; questionIndex < questions.size(); questionIndex++){
            responses.add(questions.get(questionIndex).createResponse());
        }
        

        ui.print("Survey " + "\"" + title + "\" completed");
        ui.present();
        

        ResponseSet responseSet = new ResponseSet(responses);

        SerializationController serializer = new SerializationController();

        try {
            String outname = serializer.writeObjectWithFilename(responseSet, title, ".res");
            ui.print("Responses successfully saved to \"" + outname + "\"");
            ui.present();
            
        } catch (Exception e) {
            ui.print("Exception occurred. Please try again.");
            ui.print("Details: " + e.getLocalizedMessage());
            ui.present();
            
        }
    
    }

    
    public String display() {
        String outputString = title + "\n";
        for(int questionIndex = 0; questionIndex < questions.size(); questionIndex++){
            outputString += "Question " + (questionIndex + 1) + "\n" + this.questions.get(questionIndex).display() + "\n";

        }

        return outputString;
    }


}
