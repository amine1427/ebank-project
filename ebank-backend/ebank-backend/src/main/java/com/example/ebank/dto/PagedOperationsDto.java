package com.example.ebank.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data @Builder
public class PagedOperationsDto {
  private List<OperationDto> items;
  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
}
