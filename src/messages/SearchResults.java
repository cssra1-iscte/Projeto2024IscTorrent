package messages;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class SearchResults implements Message, Serializable {
	
	private List<FileSearchResult> results;

	public SearchResults(List<FileSearchResult> results) {
		super();
		this.results = results;
	}
	
	public List<FileSearchResult> getResults() {
		return results;
	}
	
	
}
