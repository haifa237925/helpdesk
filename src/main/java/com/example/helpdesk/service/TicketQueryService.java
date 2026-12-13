package com.example.helpdesk.service;

import com.example.helpdesk.dto.TicketDetail;
import com.example.helpdesk.dto.TicketStats;
import com.example.helpdesk.dto.TicketSummary;

import java.util.List;

/** ISP : interface de lecture uniquement. */
public interface TicketQueryService {
    List<TicketSummary> findAll();
    List<TicketSummary> findByRequester(Long requesterId);
    TicketDetail findById(Long id);
    TicketStats stats();
}
