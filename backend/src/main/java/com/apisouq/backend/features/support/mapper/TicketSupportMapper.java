package com.apisouq.backend.features.support.mapper;

import com.apisouq.backend.features.support.dto.TicketResponse;
import com.apisouq.backend.features.support.entity.TicketEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TicketSupportMapper {

    public TicketResponse toResponse(TicketEntity ticket) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<TicketResponse> toResponseList(List<TicketEntity> tickets) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
