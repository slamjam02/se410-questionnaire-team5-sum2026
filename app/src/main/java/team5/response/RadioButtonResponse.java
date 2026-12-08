package team5.response;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class RadioButtonResponse extends Response{
    private static final long serialVersionUID = 5L;

    private int selection;


    public RadioButtonResponse(int selection) {
        this.selection = selection;
    }


	@Override
	public boolean equals(Response other) {
		if (!(other instanceof RadioButtonResponse)) {
			return false;
		}
		RadioButtonResponse o = (RadioButtonResponse) other;
		return selection == o.selection;
	}

	@Override
	public String toString() {
		return "" + selection;
	}

	@Override
	public String tabulate(List<Response> responses) {
		HashMap<Integer, Integer> counts = new HashMap<>();
		for (Response res : responses) {
			Integer i = ((RadioButtonResponse) res).selection;
			counts.put(i, counts.getOrDefault(i, 0) + 1);
		}
		StringBuilder str = new StringBuilder();
		for (Map.Entry<Integer, Integer> e : counts.entrySet()) {
			str.append((e.getKey() + 1) + ": " + e.getValue() + "\n");
		}
		return str.toString();
	}
}
