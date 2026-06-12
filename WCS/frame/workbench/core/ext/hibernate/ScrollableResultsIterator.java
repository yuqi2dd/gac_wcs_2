package workbench.core.ext.hibernate;

import java.util.Iterator;

import org.hibernate.ScrollableResults;

import workbench.exceptions.global.exceptions.Exceptions;

public class ScrollableResultsIterator implements Iterator{
	ScrollableResults sr;
	
	public ScrollableResultsIterator(ScrollableResults sr){
		this.sr = sr;
	}
	
	public boolean hasNext(){
		return !sr.isLast();
	}
	
	public Object next(){
		if(!sr.next())
			throw Exceptions.code("db.err_no_next");
		return sr.get(0);
	}
	
	public void remove(){
		throw Exceptions.notAllowed();
	}
}
