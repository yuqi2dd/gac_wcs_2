package workbench.core.model.view;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-7
 */
public abstract class AbstractTablePageViewer implements IPageViewer,Serializable{
	List filters;
	List orders;
	
	public List getFilters(){
		return filters;
	}
	
	public List getOrders(){
		return orders;
	}
	
	public boolean hasFilter(){
		return filters != null && filters.size() > 0;
	}
	
	public boolean hasOrder(){
		return orders != null && orders.size() > 0;
	}
	
	public FilterItem getFilter(){
		if(filters == null || filters.isEmpty())
			return null;
		return (FilterItem)filters.get(0);
	}
	
	public OrderItem getOrder(){
		if(orders == null || orders.isEmpty())
			return null;
		return (OrderItem)orders.get(0);
	}
	
	public String getFilterField(){
		FilterItem filter = getFilter();
		if(filter == null)
			return null;
		return filter.getFilterField();
	}
	
	public Object getFilterValue(){
		FilterItem filter = getFilter();
		if(filter == null)
			return null;
		return filter.getFilterValue();
	}
	
	public String getOrderField(){
		OrderItem order = getOrder();
		if(order == null)
			return null;
		return order.getOrderField();
	}
	
	public boolean isOrderAsc(){
		OrderItem order = getOrder();
		if(order == null)
			return false;
		return order.isAsc();
	}
	
	public void clearFilters(){
		if(filters != null)
			filters.clear();
		markChange();
	}
	
	public void clearOrders(){
		if(orders != null)
			orders.clear();
		markChange();
	}
	
	public boolean addFilter(String filterField, Object filterValue){
		FilterItem filter = new FilterItem(filterField,filterValue);
		if(filters == null){
			filters = new ArrayList(3);
		}else if(filters.contains(filter)){
			return false;
		}
		filters.add(filter);
		markChange();
		return true;
	}
	
	public boolean addOrder(String orderField, boolean asc){
		OrderItem order = new OrderItem(orderField, asc);
		if(orders == null){
			orders = new ArrayList(3);
		}else if(orders.contains(order)){
			return false;
		}
		orders.add(order);
		markChange();
		return true;
	}
	
	public void setFilter(String filterField, Object filterValue){
		clearFilters();
		addFilter(filterField, filterValue);
	}
	
	public void setOrder(String orderField, boolean asc){
		clearOrders();
		addOrder(orderField, asc);
	}
	
	protected void markChange(){}
	
	public List getAll(){
		return getViewer().getAll();
	}
	
	public int getTotalCount(){
		return getViewer().getTotalCount();
	}
	
	public List listPage(int startPos, int maxCount){
		return getViewer().listPage(startPos, maxCount);
	}
	public List listPage(int startPos, int maxCount,boolean readOnly){
		return getViewer().listPage(startPos, maxCount,readOnly);
	}
	
	public Object getOne(int pos){
		return getViewer().getOne(pos);
	}

	abstract protected IPageViewer getViewer();
}
