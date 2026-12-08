package team5.response;

import java.util.List;

public class EssayResponse extends ShortResponse{
    private static final long serialVersionUID = 5L;

    public EssayResponse(String essay){
		super(essay);
    }


	@Override
	public boolean equals(Response other) {
		return false;
	}

	@Override
	public boolean isGradeable() {
		return false;
	}

	@Override
	public String tabulate(List<Response> responses) {
		StringBuilder str = new StringBuilder();
		for (Response res : responses) {
			str.append(((EssayResponse) res).essay + "\n\n");
		}
		return str.toString();
	}
}
