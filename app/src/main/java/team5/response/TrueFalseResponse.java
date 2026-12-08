package team5.response;

import java.util.List;

public class TrueFalseResponse extends Response{
    private static final long serialVersionUID = 5L;
    private boolean choice;
    
    public TrueFalseResponse(boolean choice){
        this.choice = choice;
    }


	@Override
	public boolean equals(Response other) {
		if (!(other instanceof TrueFalseResponse)) {
			return false;
		}
		TrueFalseResponse o = (TrueFalseResponse) other;
		return choice == o.choice;
	}

	@Override
	public String toString() {
		if (choice) { return "True"; } 
		return "False";
	}

	@Override
	public String tabulate(List<Response> responses) {
		int trues = 0;
		for (Response res : responses) {
			if (((TrueFalseResponse) res).choice) {
				trues++;
			}
		}
		return "True: " + trues + "\nFalse: " + (responses.size() - trues) + "\n";
	}
}
