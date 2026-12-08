package team5.response;
import java.util.Date;
import java.util.TimeZone;
import java.util.List;
import java.util.HashMap;
import java.util.Map;


import java.text.SimpleDateFormat;

public class DateResponse extends Response{
    private static final long serialVersionUID = 5L;

    private Date selection;

    public DateResponse(Date selection){
        this.selection = (Date) selection.clone();
    }

	@Override
	public String toString() {
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		dateFormat.setTimeZone(TimeZone.getDefault());
		dateFormat.setLenient(false);
		return dateFormat.format(selection);
	}


	@Override
	public boolean equals(Response other) {
		if (!(other instanceof DateResponse)) {
			return false;
		}
		DateResponse o = (DateResponse) other;
		return selection.equals(o.selection);
	}

	@Override
	public String tabulate(List<Response> responses) {
		HashMap<Date, Integer> counts = new HashMap<>();
		for (Response res : responses) {
			Date d = ((DateResponse) res).selection;
			counts.put(d, counts.getOrDefault(d, 0) + 1);
		}
		StringBuilder str = new StringBuilder();
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		dateFormat.setTimeZone(TimeZone.getDefault());
		dateFormat.setLenient(false);
		for (Map.Entry<Date, Integer> e : counts.entrySet()) {
			str.append(dateFormat.format(e.getKey()) + ": " + e.getValue() + "\n");
		}
		return str.toString();
	}
}
