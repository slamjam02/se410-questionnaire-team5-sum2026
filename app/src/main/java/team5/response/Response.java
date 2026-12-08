package team5.response;

import java.io.Serializable;
import java.util.List;

public abstract class Response implements Serializable{
	public abstract String toString();
	public abstract boolean equals(Response other);
	public abstract String tabulate(List<Response> responses);

	public boolean isGradeable() {
		return true;
	}
}
