package com.ucunav.backend.dto;

import java.util.List;

public record AdminLogsResponse(List<AdminActivityLogDto> items, int page, int totalPages, long totalItems) {
}
