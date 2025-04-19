package vn.f19.contrast.dto;

import java.util.List;

public class PaginatedResponse<T> {
	private List<T> data;
	private int totalItems;
	private int page;
	private int pageSize;
	private int status;
	private String error;

	public PaginatedResponse() {
	}

	public PaginatedResponse(List<T> data, int totalItems, int page, int pageSize) {
		super();
		this.data = data;
		this.totalItems = totalItems;
		this.page = page;
		this.pageSize = pageSize;
		this.status = 1;
		this.error = null;
	}

	public PaginatedResponse(List<T> data, int totalItems, int page, int pageSize, int status, String error) {
		super();
		this.data = data;
		this.totalItems = totalItems;
		this.page = page;
		this.pageSize = pageSize;
		this.status = status;
		this.error = error;
	}

	// Static factory method for error responses
	public static <T> PaginatedResponse<T> error(String errorMessage) {
		return new PaginatedResponse<>(null, 0, 0, 0, 0, errorMessage);
	}

	public List<T> getData() {
		return data;
	}

	public void setData(List<T> data) {
		this.data = data;
	}

	public int getTotalItems() {
		return totalItems;
	}

	public void setTotalItems(int totalItems) {
		this.totalItems = totalItems;
	}

	public int getPage() {
		return page;
	}

	public void setPage(int page) {
		this.page = page;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}
}