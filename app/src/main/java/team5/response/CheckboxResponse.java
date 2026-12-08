package team5.response;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class CheckboxResponse extends Response{
    private static final long serialVersionUID = 5L;

    private List<Integer> selections;

    public CheckboxResponse(List<Integer> selections){
        this.selections = selections;
    }

	@Override
	public String toString() {
		String output = "";
		for (int selectionIndex = 0; selectionIndex < selections.size(); selectionIndex++) {
			output += "[" + selections.get(selectionIndex) + "]";

		}
		return output;
	}

	@Override
	public boolean equals(Response other) {
		if (!(other instanceof CheckboxResponse)) {
			return false;
		}
		CheckboxResponse o = (CheckboxResponse) other;
		if (o.selections.size() != selections.size()) {
			return false;
		}
		for (int s : selections) {
			if (!o.selections.contains(s)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public String tabulate(List<Response> responses) {
		HashMap<Integer, Integer> counts = new HashMap<>();
		for (Response res : responses) {
			for (int s : ((CheckboxResponse) res).selections) {
				counts.put(s, counts.getOrDefault(s, 0) + 1);
			}
		}
		StringBuilder str = new StringBuilder();
		for (Map.Entry<Integer, Integer> e : counts.entrySet()) {
			str.append((e.getKey() + 1) + ": " + e.getValue() + "\n");
		}
		return str.toString();
	}
}
