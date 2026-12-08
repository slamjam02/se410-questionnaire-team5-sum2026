package team5.questionnaire;


import team5.question.Question;
import team5.response.Response;
import team5.io.SerializationController;
import team5.io.TxtExporter;

import java.util.*;

public class Test extends Survey {
	protected ArrayList<Response> correctAnswers = new ArrayList<>();

	public void displaySurveyMenu() {
		String mainMenuPrompt = "What would you like to do?";

		ArrayList<String> mainMenuOptions = new ArrayList<>();
		mainMenuOptions.add("Display test");
		mainMenuOptions.add("Display test with correct answers");
		mainMenuOptions.add("Take test");
		mainMenuOptions.add("Save test");
		mainMenuOptions.add("Export test to TXT");
		mainMenuOptions.add("Export test to TXT with correct answers");
		// There should be an option to Export test with Correct answers
		mainMenuOptions.add("Export responses to CSV");
		mainMenuOptions.add("Tabulate responses");
		mainMenuOptions.add("Edit test");
		mainMenuOptions.add("Grade test");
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
				// Display with correct answers
				case 1:
					ui.print(displayWithCorrectAnswers());
					ui.present();
					break;
				// Take
				case 2:
					take();
					break;
				// Save
				case 3:
					save();
					break;
				// Export test
				case 4:
					exportSurvey();
					break;
				// Export responses
				case 5:
					exportTest();
					break;
				case 6:
					exportResponses();
					break;
				// Tabulate
				case 7:
					tabulate();
					break;
				// Edit
				case 8:
					edit();
					break;
				// Grade
				case 9:
					grade();
					break;
				// Exit
				default:
					return;
			}
		}
	}

	private void exportTest() {
		try {
            TxtExporter exporter = new TxtExporter(title);
            exporter.print(displayWithCorrectAnswers());

            ui.print("Survey successfully exported to \"" + title + ".txt\"");
			ui.present();
        } catch (Exception e) {
            ui.print("Exception occurred. Please try again.");
            ui.print("Details: " + e.getLocalizedMessage());
			ui.present();
        }
	}

	@Override
	protected void addQuestion(Question question) {
		super.addQuestion(question);
		ui.print("Enter the correct answer:");
		question.take();
		ui.present();
		correctAnswers.add(question.createResponse());
	}

	@Override
	protected void editQuestion(int index) {
		super.editQuestion(index);
		ui.print("Current correct answer: \n" + correctAnswers.get(index).toString());
		java.util.concurrent.CompletableFuture<Boolean> _tf = ui.getTrueFalse("Do you want to edit the correct answer?");
		ui.present();
		boolean shouldAsk = _tf.join();
		
		if (shouldAsk) {
			Question question = questions.get(index);
			ui.print("Enter the correct answer:");
			question.display();
			ui.present();
			correctAnswers.add(index, question.createResponse());
			
		}
	}

	public String displayWithCorrectAnswers() {
		String outputString = title + "\n";
		for(int questionIndex = 0; questionIndex < questions.size(); questionIndex++){
			outputString += "Question " + (questionIndex + 1) + "\n";
			outputString += this.questions.get(questionIndex).display() + "\n" + "Correct Answer: \n";
			outputString += correctAnswers.get(questionIndex).toString() + "\n";
		}

		return outputString;
	}

	public void grade() {
		String filename = (new SerializationController()).getFilenameWithPrefixAndExtension(ui, title, ".res");
		ResponseSet set = (ResponseSet) (new SerializationController()).readObjectFromFilename(filename);
		List<Response> responses = set.getResponses();
		int gradeable = 0;
		int correct = 0;
		for (int i = 0; i < responses.size(); i++) {
			if (responses.get(i).isGradeable()) {
				gradeable++;
				if (responses.get(i).equals(correctAnswers.get(i))) {
					correct++;
				}
			}
		}
		ui.print("You received "
			+ Math.round(100f * correct / questions.size())
			+ " on the test. The test was worth 100 points, but only "
			+ Math.round(100f * gradeable / questions.size())
			+ " of those points could be auto graded.");
		ui.present();
		
	}
}
