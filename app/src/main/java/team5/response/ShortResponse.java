package team5.response;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class ShortResponse extends Response{
    private static final long serialVersionUID = 5L;

    protected String essay;

    public ShortResponse(String essay){
        this.essay = essay;
    }

	@Override
	public String toString() {
		return essay;
	}

	@Override
	public boolean equals(Response other) {
		if (!(other instanceof ShortResponse)) {
			return false;
		}
		ShortResponse o = (ShortResponse) other;
		return essay.equals(o.essay);
	}

	@Override
	public String tabulate(List<Response> responses) {
		HashMap<String, Integer> counts = new HashMap<>();
		for (Response res : responses) {
			String s = ((ShortResponse) res).essay;
			counts.put(s, counts.getOrDefault(s, 0) + 1);
		}
		StringBuilder str = new StringBuilder();
		for (Map.Entry e : counts.entrySet()) {
			str.append(e.getKey() + ": " + e.getValue() + "\n");
		}
		return str.toString();
	}
}
