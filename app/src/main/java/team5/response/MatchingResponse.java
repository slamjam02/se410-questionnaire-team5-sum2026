package team5.response;

import java.util.*;

import team5.Pair;

public class MatchingResponse extends Response{
    private static final long serialVersionUID = 5L;
    private List<Pair<Character, Character>> matches;

    public MatchingResponse(List<Pair<Character, Character>> matches){
        this.matches = matches;
    }

	@Override
	public String toString() {
		String output = "";
		for (int matchIndex = 0; matchIndex < matches.size(); matchIndex++) {
			output += "[" + matches.get(matchIndex).getFirst() + matches.get(matchIndex).getSecond() + "]";
		}
		return output;
	}



	@Override
	public boolean equals(Response other) {
		if (!(other instanceof MatchingResponse)) {
			return false;
		}
		MatchingResponse o = (MatchingResponse) other;
		if (matches.size() != o.matches.size()) {
			return false;
		}
		outerloop: for (Pair<Character, Character> pair : matches) {
			for (Pair<Character, Character> oPair : o.matches) {
				if (pair.equals(oPair)) {
					continue outerloop;
				}
			}
			return false;
		}
		return true;
	}

	@Override
	public String tabulate(List<Response> responses) {
		StringBuilder str = new StringBuilder();
		for (Response res : responses) {
			str.append(((MatchingResponse) res).toString() + "\n");
		}
		return str.toString();
	}
}
