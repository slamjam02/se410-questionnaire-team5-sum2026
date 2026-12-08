package team5.questionnaire;
import java.io.Serializable;
import java.util.*;
import team5.response.*;

public class ResponseSet implements Serializable {
    protected ArrayList<Response> responses;

    public ResponseSet(ArrayList<Response> responses){
        this.responses = responses;
    }

	public List<Response> getResponses() {
		return responses;
	}
}
